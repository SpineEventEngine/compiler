#!/usr/bin/env python3

# Copyright 2026 CodeMatters, Lda.
#
# Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file
# except in compliance with the License. You may obtain a copy of the License at
#
# https://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software distributed under
# the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
# either express or implied. See the License for the specific language governing permissions
# and limitations under the License.

import os
import subprocess
import sys

script_path = sys.argv[0]
app_home = os.path.abspath(os.path.dirname(os.path.dirname(script_path)))

cp="$classpath".replace("\$APP_HOME", app_home)

option_names = ["--ucp", "--user-classpath"]
args = sys.argv[1:]
for i, arg in enumerate(args):
    if arg in option_names:
        user_classpath = args[i + 1]
        cp += ":" + user_classpath
        break

command = ['java', '-cp', cp, '${mainClassName}']
command.extend(args)
subprocess.run(command)
