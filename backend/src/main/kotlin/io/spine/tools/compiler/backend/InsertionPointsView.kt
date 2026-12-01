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

import io.spine.core.Subscribe
import io.spine.tools.compiler.ast.File
import io.spine.tools.compiler.plugin.View
import io.spine.tools.compiler.render.InsertedPoints
import io.spine.tools.compiler.render.event.InsertionPointPrinted
import io.spine.tools.compiler.render.insertedPoint

/**
 * A view of insertion points added to a single code file.
 */
internal class InsertionPointsView : View<File, InsertedPoints, InsertedPoints.Builder>() {

    @Subscribe
    internal fun on(e: InsertionPointPrinted) = alter {
        file = e.file
        addPoint(insertedPoint {
            file = e.file
            label = e.label
            representationInCode = e.representationInCode
        })
    }
}
