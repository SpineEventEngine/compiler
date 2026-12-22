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

package io.spine.tools.compiler.ast

import com.google.protobuf.DescriptorProtos.FileDescriptorProto
import com.google.protobuf.DescriptorProtos.SourceCodeInfo.Location

/**
 * Provides locations in a Protobuf file.
 */
public abstract class Locations protected constructor(locations: List<Location>)  {

    private val map: Map<LocationPath, Location> = locations.associateBy(
        LocationPath.Companion::from
    )

    /**
     * Creates an instance with locations from the given file.
     */
    protected constructor(file: FileDescriptorProto) : this(file.sourceCodeInfo.locationList)

    /**
     * Obtains a location for the given path.
     *
     * @return The location or [Location.getDefaultInstance] if there is no location with
     *   the given path.
     */
    internal fun locationAt(path: LocationPath): Location =
        map[path] ?: Location.getDefaultInstance()
}
