/**
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 *  to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 *  with the License.  You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.creadur.whisker.fromxml;

import static org.assertj.core.api.Assertions.assertThat;

import org.apache.creadur.whisker.model.License;
import org.apache.creadur.whisker.model.LicenseTemplateException;

import org.jdom2.CDATA;
import org.jdom2.Element;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class JDomBuilderLicenseTest {

    private JDomBuilder subject;

    @BeforeEach
    void setUp() {
        subject = new JDomBuilder();
    }

    @Test
    void licenseWithNameUrl() {
        checkSetNameUrlId("a name", "some url", "some id");
        checkSetNameUrlId("name", "url", "id");
        checkSetNameUrlId("NAME", "URL", "ID");
        checkSetNameUrlId("a name", "  some url  ", "  some id  ");
    }

    /**
     * @param nameValue
     * @param urlValue
     * @param idValue
     */
    private void checkSetNameUrlId(final String nameValue,
            final String urlValue, final String idValue) {
        final License result = subject.license(new Element("license")
                    .setAttribute("name", nameValue)
                    .setAttribute("url", urlValue)
                    .setAttribute("id", idValue));
        assertThat(result).as("Builder should build").isNotNull();
        assertThat(result.getId()).as("Set id").isEqualTo(idValue);
        assertThat(result.getURL()).as("Set url").isEqualTo(urlValue);
        assertThat(result.getName()).as("Set name").isEqualTo(nameValue);
    }

    /**
     * Only lower case is allowed by the schema, but any case is accepted.
     */
    @ParameterizedTest
    @ValueSource(strings = {"yes", "YES", "Yes"})
    void licenseRequiresSourceTrue(final String requiresSource) {
        assertThat(licenseWithSource(requiresSource).isSourceRequired())
            .as("Expected required source to be set regardless of case")
            .isTrue();
    }

    @Test
    void licenseRequiresSourceFalse() {
        assertThat(licenseWithSource("no").isSourceRequired()).as("Expected required source not to be set").isFalse();
    }

    @Test
    void licenseRequiresSourceDefault() {
        final License result = subject.license(new Element("license")
            .setAttribute("name", "name Value")
            .setAttribute("url", "urlValue")
            .setAttribute("id", "idValue"));
        assertThat(result).as("Builder should build").isNotNull();
        assertThat(result.isSourceRequired()).as("Expected to default to false").isFalse();
    }

    /**
     * @param requireSourceValue
     * @return
     */
    private License licenseWithSource(final String requireSourceValue) {
        final License result = subject.license(new Element("license")
            .setAttribute("name", "name Value")
            .setAttribute("url", "urlValue")
            .setAttribute("id", "idValue")
            .setAttribute("requires-source", requireSourceValue));
        assertThat(result).as("Builder should build").isNotNull();
        return result;
    }

    @Test
    void licenseNoParameters() {
        final License result = subject.license(new Element("license")
            .setAttribute("name", "name Value")
            .setAttribute("url", "urlValue")
            .setAttribute("id", "idValue")
            .setContent(new Element("template")));
        assertThat(result).as("Builder should build").isNotNull();
        assertThat(result.getExpectedParameters())
            .as("No parameters in template so collection should be empty")
            .isEmpty();
    }

    @Test
    void licenseOneParameter() {
        final String parameterName = "whatever";
        final License result = subject.license(new Element("license")
            .setAttribute("name", "name Value")
            .setAttribute("url", "urlValue")
            .setAttribute("id", "idValue")
            .setContent(new Element("template").setContent(new Element("parameter-name").setContent(new CDATA(parameterName)))));
        assertThat(result).as("Builder should build").isNotNull();
        assertThat(result.getExpectedParameters())
            .as("Parameter name should be set from xml")
            .containsExactly(parameterName);
    }

    @Test
    void licenseTwoParameters() {
        final String parameterName = "whatever";
        final License result = subject.license(new Element("license")
            .setAttribute("name", "name Value")
            .setAttribute("url", "urlValue")
            .setAttribute("id", "idValue")
            .setContent(new Element("template")
                .addContent(new Element("parameter-name").setContent(new CDATA(parameterName)))
                .addContent(new Element("parameter-name").setContent(new CDATA(parameterName + "2")))
                ));
        assertThat(result).as("Builder should build").isNotNull();
        assertThat(result.getExpectedParameters()).as("Two parameters in template").hasSize(2);
    }

    @Test
    void licenseBaseText() throws LicenseTemplateException {
        final String text = "Some text";
        final License result = subject.license(new Element("license")
            .setAttribute("name", "name Value")
            .setAttribute("url", "urlValue")
            .setAttribute("id", "idValue")
            .setContent(new Element("text").setContent(new CDATA(text))));
        assertThat(result).as("Builder should build").isNotNull();
        assertThat(result.getText()).as("Expected base text to be set").isEqualTo(text);
    }
}
