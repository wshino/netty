/*
 * Copyright 2014 The Netty Project
 *
 * The Netty Project licenses this file to you under the Apache License,
 * version 2.0 (the "License"); you may not use this file except in compliance
 * with the License. You may obtain a copy of the License at:
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations
 * under the License.
 */

package io.netty.resolver;

import io.netty.util.concurrent.EventExecutor;
import io.netty.util.concurrent.Future;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.net.UnknownHostException;
import java.nio.channels.UnsupportedAddressTypeException;

public class JdkDomainNameResolver implements NameResolver {

    private final EventExecutor executor;

    public JdkDomainNameResolver(EventExecutor executor) {
        if (executor == null) {
            throw new NullPointerException("executor");
        }

        this.executor = executor;
    }

    @Override
    public EventExecutor executor() {
        return executor;
    }

    @Override
    public boolean isSupported(SocketAddress address) {
        return address instanceof InetSocketAddress;
    }

    @Override
    public boolean isResolved(SocketAddress address) {
        if (!(address instanceof InetSocketAddress)) {
            throw new UnsupportedAddressTypeException();
        }

        return !((InetSocketAddress) address).isUnresolved();
    }

    @Override
    public Future<SocketAddress> resolve(String inetHost, int inetPort) {
        if (inetHost == null) {
            throw new NullPointerException("inetHost");
        }

        return resolve(InetSocketAddress.createUnresolved(inetHost, inetPort));
    }

    @Override
    public Future<SocketAddress> resolve(SocketAddress unresolvedAddress) {
        if (unresolvedAddress == null) {
            throw new NullPointerException("unresolvedAddress");
        }

        if (!(unresolvedAddress instanceof InetSocketAddress)) {
            return executor().newFailedFuture(new UnsupportedAddressTypeException());
        }

        final InetSocketAddress unresolvedInetAddress = (InetSocketAddress) unresolvedAddress;
        if (!unresolvedInetAddress.isUnresolved()) {
            // Resolved already.  No need to perform a lookup.
            return executor().newSucceededFuture(unresolvedAddress);
        }

        try {
            return executor().newSucceededFuture(
                    (SocketAddress) new InetSocketAddress(
                            InetAddress.getByName(unresolvedInetAddress.getHostString()),
                            unresolvedInetAddress.getPort()));
        } catch (UnknownHostException e) {
            return executor().newFailedFuture(e);
        }
    }
}
