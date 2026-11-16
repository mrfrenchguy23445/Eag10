/*
 * Copyright (C) 2011 Google Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package eag.shaded.gson.internal;

import java.io.ObjectInputStream;
import java.io.ObjectStreamClass;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Do sneaky things to allocate objects without invoking their constructors.
 *
 * @author Joel Leitch
 * @author Jesse Wilson
 */
public abstract class UnsafeAllocator {
  public abstract <T> T newInstance(Class<T> c) throws Exception;

  /**
   * Eaglercraft: sun.misc.Unsafe does not exist in the browser, instances are created through
   * the no-arg constructor instead.
   */
  public static UnsafeAllocator create() {
    return new UnsafeAllocator() {
      @Override
      public <T> T newInstance(Class<T> c) throws Exception {
        try {
          java.lang.reflect.Constructor<T> constructor = c.getDeclaredConstructor();
          constructor.setAccessible(true);
          return constructor.newInstance();
        } catch (NoSuchMethodException e) {
          throw new UnsupportedOperationException("Unable to create instance of " + c + "; no no-args constructor");
        }
      }
    };
  }
}
