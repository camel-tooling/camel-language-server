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
package com.github.cameltooling.lsp.internal.util;

import java.util.Objects;

import org.apache.camel.v1.kameletspec.Definition;

import com.github.cameltooling.lsp.internal.catalog.util.KameletsCatalogManager;

/**
 * The descriptions of the Kamelets catalog that the Language Server uses. Tests expect these rather than a copy of the
 * texts, because a Kamelets release can reword them.
 */
public class KameletDescriptions {

	private static final KameletsCatalogManager KAMELETS = new KameletsCatalogManager();

	private KameletDescriptions() {
	}

	/**
	 * @param kameletName
	 * @return the description of the Kamelet of the catalog
	 */
	public static String kameletDescription(String kameletName) {
		return getDefinition(kameletName).getDescription();
	}

	/**
	 * @param kameletName
	 * @param propertyName
	 * @return the description of the property of the Kamelet of the catalog
	 */
	public static String kameletPropertyDescription(String kameletName, String propertyName) {
		return Objects.requireNonNull(getDefinition(kameletName).getProperties().get(propertyName),
				() -> "No property " + propertyName + " in the Kamelet " + kameletName).getDescription();
	}

	private static Definition getDefinition(String kameletName) {
		return Objects.requireNonNull(KAMELETS.getKameletDefinition(kameletName), () -> "No Kamelet " + kameletName + " in the catalog");
	}

}
