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

package io.spine.tools.compiler;

/**
 * Main constants of the Spine Compiler SDK.
 */
public final class Constants {

    /**
     * The logging domain for operations performed by Spine Logging.
     */
    public static final String LOGGING_DOMAIN = "Spine Compiler";

    /**
     * The prefix for logging operations performed by loggers other than Spine Logging.
     */
    public static final String LOGGING_PREFIX = '[' + LOGGING_DOMAIN + "] ";

    /**
     * The name of the Compiler command-line application main class.
     */
    @SuppressWarnings(
            /* Duplications are in the generated test code. */
            "DuplicateStringLiteralInspection"
    )
    public static final String CLI_APP_CLASS = "io.spine.tools.compiler.cli.app.MainKt";

    /**
     * Prevents instantiation of this utility class.
     */
    private Constants() {
    }
}
