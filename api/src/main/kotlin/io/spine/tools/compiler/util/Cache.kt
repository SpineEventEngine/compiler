/*
 * Copyright 2026 CodeMatters, Lda.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file
 * except in compliance with the License. You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under
 * the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language governing permissions
 * and limitations under the License.
 */

package io.spine.tools.compiler.util

import com.github.benmanes.caffeine.cache.Caffeine
import kotlinx.coroutines.runBlocking

/**
 * Abstract base for classes caching instances of [V] created for keys of the type [K].
 *
 * @param K The type in response to which cached values are created.
 * @param V The type of values stored in the cache.
 *
 * @param initialCapacity The initial capacity of the cache.
 */
public abstract class Cache<K: Any, V: Any>(private val initialCapacity: Int = 100) {

    private val syncCache = Caffeine.newBuilder()
        .initialCapacity(this@Cache.initialCapacity)
        .build<K, V>()

    /**
     * Creates an instance of the cached value for the given key.
     *
     * @param key The key for creating the value.
     * @param param Additional parameter for creating the value.
     * @see get
     */
    protected abstract fun create(key: K, param: Any?): V

    /**
     * Obtains or creates an instance for the given file.
     *
     * @param key The key for obtaining the value.
     * @param param Additional parameter for creating the value.
     * @see create
     */
    protected fun get(key: K, param: Any? = null): V {
        return synchronized(this) {
            runBlocking {
                syncCache.get(key) {
                    create(key, param)
                }
            }
        }
    }

    /**
     * Clears the cache.
     *
     * Clearing the cache may be useful in between tests to avoid stale instances.
     */
    public fun clearCache() {
        synchronized(this) {
            syncCache.invalidateAll()
        }
    }
}
