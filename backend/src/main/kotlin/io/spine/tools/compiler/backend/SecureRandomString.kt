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

package io.spine.tools.compiler.backend

import java.security.SecureRandom
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

/**
 * Generates a random URL-safe base64-encoded string.
 *
 * @see <a href="https://neilmadden.blog/2018/08/30/moving-away-from-uuids/">
 *     Moving away from UUIDs</a>
 * @see <a href="https://github.com/LableOrg/java-uniqueid>java-uniqueid">java-uniqueid</a>
 * @see <a href="https://github.com/nikbucher/j-nanoid">j-nanoid</a>
 */
@OptIn(ExperimentalEncodingApi::class)
public object SecureRandomString {

    private const val DEFAULT_SIZE = 20

    private val random: SecureRandom by lazy {
        SecureRandom()
    }

    private val encoder: Base64 by lazy {
        Base64.UrlSafe
    }

    public fun generate(size: Int = DEFAULT_SIZE): String {
        val buffer = ByteArray(size)
        random.nextBytes(buffer)
        return encoder.encode(buffer)
    }
}
