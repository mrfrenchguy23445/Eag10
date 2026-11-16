/**
 * Copyright (C) 2008 Google Inc.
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

import java.lang.reflect.Type;
import java.util.Collection;
import java.util.Map;

/**
 * Eaglercraft: browsers have no java.lang.reflect type implementations (ParameterizedType,
 * GenericArrayType, TypeVariable, WildcardType), so every generic type is treated as its raw
 * class. The public surface of the original class is kept so the rest of gson still compiles.
 */
public final class $Gson$Types {
  static final Type[] EMPTY_TYPE_ARRAY = new Type[] {};

  private $Gson$Types() {}

  public static Type newParameterizedTypeWithOwner(
      Type ownerType, Type rawType, Type... typeArguments) {
    return rawType;
  }

  public static Type arrayOf(Type componentType) {
    return componentType;
  }

  public static Type subtypeOf(Type bound) {
    return bound;
  }

  public static Type supertypeOf(Type bound) {
    return bound;
  }

  public static Type canonicalize(Type type) {
    return type;
  }

  public static Class<?> getRawType(Type type) {
    if (type instanceof Class<?>) {
      return (Class<?>) type;
    }

    return Object.class;
  }

  static boolean equal(Object a, Object b) {
    return a == b || (a != null && a.equals(b));
  }

  public static boolean equals(Type a, Type b) {
    return a == b || (a != null && b != null && a.equals(b));
  }

  public static int hashCodeOrZero(Object o) {
    return o != null ? o.hashCode() : 0;
  }

  public static String typeToString(Type type) {
    return type instanceof Class ? ((Class<?>) type).getName() : String.valueOf(type);
  }

  public static Type getArrayComponentType(Type array) {
    if (array instanceof Class<?>) {
      return ((Class<?>) array).getComponentType();
    }

    return null;
  }

  public static Type getCollectionElementType(Type context, Class<?> contextRawType) {
    return Object.class;
  }

  public static Type[] getMapKeyAndValueTypes(Type context, Class<?> contextRawType) {
    return new Type[] { Object.class, Object.class };
  }

  public static Type getGenericSupertype(Type context, Class<?> rawType, Class<?> toResolve) {
    return toResolve;
  }

  public static Type resolve(Type context, Type contextRawType, Type toResolve) {
    return toResolve;
  }

  public static Type resolve(Type context, Type contextRawType, Type toResolve,
      Collection<Type> knownTypeVariables) {
    return toResolve;
  }

  public static Type resolve(Type context, Type contextRawType, Type toResolve,
      Map<String, Type> typeVariables) {
    return toResolve;
  }
}
