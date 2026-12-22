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

package io.spine.tools.compiler.backend.event

import com.google.protobuf.Descriptors.MethodDescriptor
import com.google.protobuf.Descriptors.ServiceDescriptor
import io.spine.base.EventMessage
import io.spine.tools.compiler.ast.ProtoFileHeader
import io.spine.tools.compiler.ast.event.ServiceEntered
import io.spine.tools.compiler.ast.event.ServiceExited
import io.spine.tools.compiler.ast.event.rpcEntered
import io.spine.tools.compiler.ast.event.rpcExited
import io.spine.tools.compiler.ast.event.rpcOptionDiscovered
import io.spine.tools.compiler.ast.event.serviceDiscovered
import io.spine.tools.compiler.ast.event.serviceEntered
import io.spine.tools.compiler.ast.event.serviceExited
import io.spine.tools.compiler.ast.event.serviceOptionDiscovered
import io.spine.tools.compiler.ast.produceOptionEvents
import io.spine.tools.compiler.ast.withAbsoluteFile
import io.spine.tools.compiler.protobuf.buildRpc
import io.spine.tools.compiler.protobuf.name
import io.spine.tools.compiler.protobuf.toService

/**
 * Produces events for a service.
 */
internal class ServiceEvents(header: ProtoFileHeader) :
    DeclarationEvents<ServiceDescriptor>(header) {

    /**
     * Yields events for the given service.
     *
     * Opens with a [ServiceEntered] event.
     * Then go the events regarding the service metadata.
     * Then go the events regarding the RPC methods.
     * At last, closes with a [ServiceExited] event.
     */
    override suspend fun SequenceScope<EventMessage>.produceEvents(
        desc: ServiceDescriptor
    ) {
        val path = header.file
        val serviceType = desc.toService().withAbsoluteFile(path)
        yield(
            serviceDiscovered {
                file = path
                service = serviceType
            }
        )
        val serviceName = desc.name()
        yield(
            serviceEntered {
                file = path
                service = serviceName
            }
        )
        produceOptionEvents(desc.options, desc) {
            serviceOptionDiscovered {
                file = path
                subject = serviceType
                option = it
            }
        }
        desc.methods.forEach {
            produceRpcEvents(it)
        }
        yield(
            serviceExited {
                file = path
                service = serviceName
            }
        )
    }

    private suspend fun SequenceScope<EventMessage>.produceRpcEvents(
        desc: MethodDescriptor
    ) {
        val serviceName = desc.service.name()
        val path = header.file
        val theRpc = buildRpc(desc, serviceName)
        yield(
            rpcEntered {
                file = path
                service = serviceName
                rpc = theRpc
            }
        )
        produceOptionEvents(desc.options, desc) {
            rpcOptionDiscovered {
                file = path
                subject = theRpc
                option = it
            }
        }
        yield(
            rpcExited {
                file = path
                service = serviceName
                rpc = theRpc.name
            }
        )
    }
}
