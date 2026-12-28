package net.minecraft.network.datasync;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import net.lax1dude.eaglercraft.v1_8.netty.DecoderException;
import net.lax1dude.eaglercraft.v1_8.netty.EncoderException;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import javax.annotation.Nullable;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ReportedException;
import org.apache.commons.lang3.ObjectUtils;

public class EntityDataManager
{
    private static final Map<String, Integer> NEXT_ID_MAP = Maps.<String, Integer>newHashMap();

    /** The entity that this data manager is for. */
    private final Entity entity;
    private final Map < Integer, EntityDataManager.DataEntry<? >> entries = Maps. < Integer, EntityDataManager.DataEntry<? >> newHashMap();
    private final net.lax1dude.eaglercraft.v1_8.concurrent.EaglerLock.ReadWriteLock lock = net.lax1dude.eaglercraft.v1_8.concurrent.EaglerLock.ReadWriteLock.INSTANCE;
    private boolean empty = true;
    private boolean dirty;

    public EntityDataManager(Entity entityIn)
    {
        this.entity = entityIn;
    }

    public static <T> DataParameter<T> createKey(Class <? extends Entity > clazz, DataSerializer<T> serializer)
    {
        int i;
        String className = clazz.getName();
        String entityClassName = Entity.class.getName();

        Integer existing = NEXT_ID_MAP.get(className);
        if (existing != null)
        {
            i = existing.intValue() + 1;
        }
        else
        {
            int j = -1;
            Class<?> oclass = clazz.getSuperclass();

            while (oclass != null)
            {
                String superName = oclass.getName();
                Integer found = NEXT_ID_MAP.get(superName);
                if (found != null)
                {
                    int candidate = found.intValue() + 1;
                    if (candidate > j)
                    {
                        j = candidate;
                    }
                }
                if (entityClassName.equals(superName) || "java.lang.Object".equals(superName))
                {
                    break;
                }
                oclass = oclass.getSuperclass();
            }

            // WASM-GC/TeaVM: superclass map lookup can miss during static init ordering.
            // If this is an Entity subclass but no parent id was found, pick a safe floor
            // so we never collide on id 0 (which crashes SPacketJoinGame player creation).
            if (j < 0 && !entityClassName.equals(className))
            {
                String directSuper = (clazz.getSuperclass() != null) ? clazz.getSuperclass().getName() : "";
                Integer entityMax = NEXT_ID_MAP.get(entityClassName);
                int entityFloor = (entityMax != null) ? (entityMax.intValue() + 1) : 6; // Entity uses 0-5

                if (entityClassName.equals(directSuper))
                {
                    j = entityFloor;
                }
                else if ("net.minecraft.entity.EntityLivingBase".equals(directSuper))
                {
                    j = Math.max(entityFloor, 11); // EntityLivingBase uses 6-10
                }
                else if ("net.minecraft.entity.player.EntityPlayer".equals(directSuper))
                {
                    j = Math.max(entityFloor, 15); // EntityPlayer uses 11-14
                }
                else
                {
                    int max = entityFloor - 1;
                    for (Integer v : NEXT_ID_MAP.values())
                    {
                        if (v != null && v.intValue() > max)
                        {
                            max = v.intValue();
                        }
                    }
                    j = max + 1;
                    System.err.println("[EntityDataManager] WARN: missing parent id map for " + className
                            + " (super=" + directSuper + "), using fallback id " + j);
                }
            }

            if (j < 0)
            {
                j = 0;
            }

            // Defensive: avoid collisions when TeaVM static init order causes a parent
            // class entry to be missing from NEXT_ID_MAP (seen as duplicate IDs in SP).
            while (idAlreadyUsed(j, className))
            {
                j++;
            }

            i = j;
        }

        if (i > 254)
        {
            throw new IllegalArgumentException("Data value id is too big with " + i + "! (Max is " + 254 + ")");
        }
        else
        {
            NEXT_ID_MAP.put(className, Integer.valueOf(i));
            return serializer.createKey(i);
        }
    }

    private static boolean idAlreadyUsed(int id, String className)
    {
        for (Map.Entry<String, Integer> e : NEXT_ID_MAP.entrySet())
        {
            Integer v = e.getValue();
            if (v != null && v.intValue() == id)
            {
                String owner = e.getKey();
                // Same class is handled by the "existing" branch; any other class
                // owning this max id means our candidate would collide.
                if (owner != null && !owner.equals(className))
                {
                    System.err.println("[EntityDataManager] WARN: id " + id + " already used by " + owner
                            + " while creating key for " + className + ", bumping");
                    return true;
                }
            }
        }
        return false;
    }

    public <T> void register(DataParameter<T> key, T value)
    {
        int i = key.getId();

        if (i > 254)
        {
            throw new IllegalArgumentException("Data value id is too big with " + i + "! (Max is " + 254 + ")");
        }
        else if (this.entries.containsKey(Integer.valueOf(i)))
        {
            throw new IllegalArgumentException("Duplicate id value for " + i + "!");
        }
        else if (DataSerializers.getSerializerId(key.getSerializer()) < 0)
        {
            throw new IllegalArgumentException("Unregistered serializer " + key.getSerializer() + " for " + i + "!");
        }
        else
        {
            this.setEntry(key, value);
        }
    }

    private <T> void setEntry(DataParameter<T> key, T value)
    {
        EntityDataManager.DataEntry<T> dataentry = new EntityDataManager.DataEntry(key, value);
        this.lock.writeLock().lock();
        this.entries.put(Integer.valueOf(key.getId()), dataentry);
        this.empty = false;
        this.lock.writeLock().unlock();
    }

    private <T> EntityDataManager.DataEntry<T> getEntry(DataParameter<T> key)
    {
        this.lock.readLock().lock();
        EntityDataManager.DataEntry<T> dataentry;

        try
        {
            dataentry = (EntityDataManager.DataEntry)this.entries.get(Integer.valueOf(key.getId()));
        }
        catch (Throwable throwable)
        {
            CrashReport crashreport = CrashReport.makeCrashReport(throwable, "Getting synched entity data");
            CrashReportCategory crashreportcategory = crashreport.makeCategory("Synched entity data");
            crashreportcategory.addCrashSection("Data ID", key);
            throw new ReportedException(crashreport);
        }

        this.lock.readLock().unlock();
        return dataentry;
    }

    public <T> T get(DataParameter<T> key)
    {
        return this.getEntry(key).getValue();
    }

    public <T> void set(DataParameter<T> key, T value)
    {
        EntityDataManager.DataEntry<T> dataentry = this.<T>getEntry(key);

        if (ObjectUtils.notEqual(value, dataentry.getValue()))
        {
            dataentry.setValue(value);
            this.entity.notifyDataManagerChange(key);
            dataentry.setDirty(true);
            this.dirty = true;
        }
    }

    public <T> void setDirty(DataParameter<T> key)
    {
        this.getEntry(key).dirty = true;
        this.dirty = true;
    }

    public boolean isDirty()
    {
        return this.dirty;
    }

    public static void writeEntries(List < EntityDataManager.DataEntry<? >> entriesIn, PacketBuffer buf) throws IOException
    {
        if (entriesIn != null)
        {
            int i = 0;

            for (int j = entriesIn.size(); i < j; ++i)
            {
                EntityDataManager.DataEntry<?> dataentry = (EntityDataManager.DataEntry)entriesIn.get(i);
                writeEntry(buf, dataentry);
            }
        }

        buf.writeByte(255);
    }

    @Nullable
    public List < EntityDataManager.DataEntry<? >> getDirty()
    {
        List < EntityDataManager.DataEntry<? >> list = null;

        if (this.dirty)
        {
            this.lock.readLock().lock();

            for (EntityDataManager.DataEntry<?> dataentry : this.entries.values())
            {
                if (dataentry.isDirty())
                {
                    dataentry.setDirty(false);

                    if (list == null)
                    {
                        list = Lists. < EntityDataManager.DataEntry<? >> newArrayList();
                    }

                    list.add(dataentry);
                }
            }

            this.lock.readLock().unlock();
        }

        this.dirty = false;
        return list;
    }

    public void writeEntries(PacketBuffer buf) throws IOException
    {
        this.lock.readLock().lock();

        for (EntityDataManager.DataEntry<?> dataentry : this.entries.values())
        {
            writeEntry(buf, dataentry);
        }

        this.lock.readLock().unlock();
        buf.writeByte(255);
    }

    @Nullable
    public List < EntityDataManager.DataEntry<? >> getAll()
    {
        List < EntityDataManager.DataEntry<? >> list = null;
        this.lock.readLock().lock();

        for (EntityDataManager.DataEntry<?> dataentry : this.entries.values())
        {
            if (list == null)
            {
                list = Lists. < EntityDataManager.DataEntry<? >> newArrayList();
            }

            list.add(dataentry);
        }

        this.lock.readLock().unlock();
        return list;
    }

    private static <T> void writeEntry(PacketBuffer buf, EntityDataManager.DataEntry<T> entry) throws IOException
    {
        DataParameter<T> dataparameter = entry.getKey();
        int i = DataSerializers.getSerializerId(dataparameter.getSerializer());

        if (i < 0)
        {
            throw new EncoderException("Unknown serializer type " + dataparameter.getSerializer());
        }
        else
        {
            buf.writeByte(dataparameter.getId());
            buf.writeVarIntToBuffer(i);
            dataparameter.getSerializer().write(buf, entry.getValue());
        }
    }

    @Nullable
    public static List < EntityDataManager.DataEntry<? >> readEntries(PacketBuffer buf) throws IOException
    {
        List < EntityDataManager.DataEntry<? >> list = null;
        int i;

        while ((i = buf.readUnsignedByte()) != 255)
        {
            if (list == null)
            {
                list = Lists. < EntityDataManager.DataEntry<? >> newArrayList();
            }

            int j = buf.readVarIntFromBuffer();
            DataSerializer<?> dataserializer = DataSerializers.getSerializer(j);

            if (dataserializer == null)
            {
                throw new DecoderException("Unknown serializer type " + j);
            }

            list.add(new EntityDataManager.DataEntry(dataserializer.createKey(i), dataserializer.read(buf)));
        }

        return list;
    }

    public void setEntryValues(List < EntityDataManager.DataEntry<? >> entriesIn)
    {
        this.lock.writeLock().lock();

        for (EntityDataManager.DataEntry<?> dataentry : entriesIn)
        {
            EntityDataManager.DataEntry<?> dataentry1 = (EntityDataManager.DataEntry)this.entries.get(Integer.valueOf(dataentry.getKey().getId()));

            if (dataentry1 != null)
            {
                this.setEntryValue(dataentry1, dataentry);
                this.entity.notifyDataManagerChange(dataentry.getKey());
            }
        }

        this.lock.writeLock().unlock();
        this.dirty = true;
    }

    protected <T> void setEntryValue(EntityDataManager.DataEntry<T> target, EntityDataManager.DataEntry<?> source)
    {
        target.setValue((T)source.getValue());
    }

    public boolean isEmpty()
    {
        return this.empty;
    }

    public void setClean()
    {
        this.dirty = false;
    }

    public static class DataEntry<T>
    {
        private final DataParameter<T> key;
        private T value;
        private boolean dirty;

        public DataEntry(DataParameter<T> keyIn, T valueIn)
        {
            this.key = keyIn;
            this.value = valueIn;
            this.dirty = true;
        }

        public DataParameter<T> getKey()
        {
            return this.key;
        }

        public void setValue(T valueIn)
        {
            this.value = valueIn;
        }

        public T getValue()
        {
            return this.value;
        }

        public boolean isDirty()
        {
            return this.dirty;
        }

        public void setDirty(boolean dirtyIn)
        {
            this.dirty = dirtyIn;
        }
    }
}
