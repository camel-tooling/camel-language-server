/**
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.github.cameltooling.lsp.internal.diagnostic;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.eclipse.lsp4j.Diagnostic;
import org.eclipse.lsp4j.PublishDiagnosticsParams;

import com.github.cameltooling.lsp.internal.CamelLanguageServer;

/**
 * Publishes the diagnostics of the documents, one instance per server.
 *
 * The diagnostics of a document are computed in parallel, so the computation of an older text of the document can
 * finish after the computation of its current text. Only the last computation started for a document publishes, and
 * a clear supersedes the computations that still run.
 */
public class DiagnosticPublisher {

	private final CamelLanguageServer camelLanguageServer;
	private final AtomicLong computationIds = new AtomicLong();
	private final Map<String, Long> lastComputations = new ConcurrentHashMap<>();

	public DiagnosticPublisher(CamelLanguageServer camelLanguageServer) {
		this.camelLanguageServer = camelLanguageServer;
	}

	/**
	 * @return the id of a new computation of the diagnostics of the document, which supersedes the earlier ones
	 */
	public long startComputation(String uri) {
		long computation = computationIds.incrementAndGet();
		lastComputations.put(uri, computation);
		return computation;
	}

	/**
	 * Publishes the diagnostics of the computation, unless a later computation or a clear of the document started since.
	 * Synchronized with {@link #clear(String)}, so that a computation that passes the check publishes before any later one.
	 */
	public synchronized void publishIfLast(String uri, long computation, List<Diagnostic> diagnostics) {
		if (lastComputations.remove(uri, computation)) {
			camelLanguageServer.getClient().publishDiagnostics(new PublishDiagnosticsParams(uri, diagnostics));
		}
	}

	/**
	 * Publishes no diagnostics for the document, as for a closed document, and supersedes its running computations.
	 */
	public synchronized void clear(String uri) {
		lastComputations.remove(uri);
		camelLanguageServer.getClient().publishDiagnostics(new PublishDiagnosticsParams(uri, Collections.emptyList()));
	}
}
