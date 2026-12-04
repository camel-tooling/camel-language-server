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

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;
import java.util.Map;

import org.eclipse.lsp4j.Diagnostic;
import org.eclipse.lsp4j.DiagnosticSeverity;
import org.eclipse.lsp4j.DiagnosticTag;
import org.junit.jupiter.api.Test;

import com.github.cameltooling.lsp.internal.settings.SettingsManager;

/**
 * The catalog of Camel 4.10 provides no YAML DSL model: the steps are the ones that Camel 4.10 knows, the structure is
 * validated with the model of the bundled catalog and the keys that Camel 4.10 knows. The catalog of Camel 4.23 provides
 * its own model, which still has the OGNL language that Camel 4.24 removed.
 */
class YamlDslDiagnosticCatalogVersionTest extends AbstractDiagnosticTest {

	private String camelCatalogVersion = "4.10.8";

	@Test
	void testStepsOfTheCatalogVersion() throws Exception {
		// serviceCall was removed after Camel 4.10, switch was added
		testDiagnostic("yaml-dsl-older-version-steps", 2, ".camel.yaml");
		assertThat(lastPublishedDiagnostics.getDiagnostics()).extracting(this::getDiagnosticMessage)
				.containsExactlyInAnyOrder("'serviceCall' is deprecated", "Unknown Camel EIP or step: 'switch'");
	}

	@Test
	void testKeysRemovedAfterTheCatalogVersionAreAccepted() throws Exception {
		// the pattern of wireTap, serviceCall, the csimple language and the toType of transform
		testDiagnostic("yaml-dsl-structure-older-version", 2, ".camel.yaml");
		assertThat(lastPublishedDiagnostics.getDiagnostics()).extracting(this::getDiagnosticMessage)
				.containsExactly("'serviceCall' is deprecated", "Unknown Camel EIP or step: 'setBdy'");
		Diagnostic unknownStep = lastPublishedDiagnostics.getDiagnostics().get(1);
		checkRange(unknownStep.getRange(), 10, 8, 10, 14);
	}

	@Test
	void testDeprecatedLanguageOfTheCatalogVersion() throws Exception {
		// OGNL, the last deprecated language, was removed in Camel 4.24
		camelCatalogVersion = "4.23.0";
		testDiagnostic("yaml-dsl-structure-route-configuration", 2, ".camel.yaml");
		assertThat(lastPublishedDiagnostics.getDiagnostics()).extracting(this::getDiagnosticMessage)
				.containsExactly("Unknown option 'onExceptionn' for 'onException'", "'ognl' is deprecated");
		Diagnostic deprecated = lastPublishedDiagnostics.getDiagnostics().get(1);
		assertThat(deprecated.getSeverity()).isEqualTo(DiagnosticSeverity.Hint);
		assertThat(deprecated.getTags()).containsExactly(DiagnosticTag.Deprecated);
		checkRange(deprecated.getRange(), 17, 10, 17, 14);
	}

	@Override
	protected Map<Object, Object> getInitializationOptions() {
		Map<Object, Object> camelInitializationOptions = new HashMap<>();
		camelInitializationOptions.put(SettingsManager.CAMEL_CATALOG_VERSION, camelCatalogVersion);
		Map<Object, Object> initializationOptions = new HashMap<>();
		initializationOptions.put(SettingsManager.TOP_LEVEL_SETTINGS_ID, camelInitializationOptions);
		return initializationOptions;
	}
}
