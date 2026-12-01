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

package io.spine.tools.compiler.cli.given

import io.spine.core.Subscribe
import io.spine.core.Where
import io.spine.protobuf.AnyPacker
import io.spine.tools.compiler.ast.TypeName
import io.spine.tools.compiler.ast.event.FieldOptionDiscovered
import io.spine.tools.compiler.cli.test.DefaultOptionsCounter
import io.spine.tools.compiler.plugin.View
import io.spine.server.route.Route
import io.spine.time.validation.Time
import io.spine.time.validation.TimeOption

/**
 * Records the processing of options defined for `SpineAnnotatedType` in `test.proto`.
 *
 * The options are defined in Spine-default `options.proto` and `time_options.proto`.
 * The corresponding test case in `CliTest` checks that these Proto options are provided
 * to the Compiler by default.
 */
class DefaultOptionsCounterView
    : View<TypeName, DefaultOptionsCounter, DefaultOptionsCounter.Builder>() {

    @Subscribe
    internal fun onWhen(
        @Where(field = "option.name", equals = "when")
        event: FieldOptionDiscovered
    ) = alter {
        timestampInFutureEncountered = readTimeOption(event).`in`.equals(Time.FUTURE)
    }

    @Subscribe
    internal fun onRequired(
        @Where(field = "option.name", equals = "required")
        event: FieldOptionDiscovered
    ) = alter {
        requiredFieldForTestEncountered = requiredFieldForTestEncountered ||
                event.subject.name.value.equals("required_field_for_test")
    }

    private fun readTimeOption(event: FieldOptionDiscovered): TimeOption =
        AnyPacker.unpack(event.option.value, TimeOption::class.java)

    companion object {

        @Route
        @JvmStatic
        fun route(e: FieldOptionDiscovered): TypeName = e.subject.declaringType
    }
}
