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
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.apache.creadur.whisker.model.License;
import org.apache.creadur.whisker.model.Organisation;
import org.apache.creadur.whisker.model.WithLicense;
import org.jdom2.CDATA;
import org.jdom2.Element;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class JDomBuilderWithLicenseTest {

    private JDomBuilder subject;

    @BeforeEach
    void setUp() {
        subject = new JDomBuilder();
    }

    @Test
    void licenseFromListThrowsMissingIDWhenEmpty() {
        final Element element = new Element("with-license").setAttribute("id", "id");
        final Map<String, License> licenses = new HashMap<String, License>();

        assertThatExceptionOfType(MissingIDException.class)
            .as("Throw an exception when the ID is missing")
            .isThrownBy(() -> subject.license(element, licenses));
    }

    @Test
    void licenseFromListThrowsMissingIDWhenIDsAreMismatched() {
        final Element element = new Element("with-license").setAttribute("id", "id");
        final Map<String, License> licenses = new HashMap<String, License>();
        addLicenseTo(licenses, "noise");

        assertThatExceptionOfType(MissingIDException.class)
            .as("Throw an exception when the ID is missing")
            .isThrownBy(() -> subject.license(element, licenses));
    }

    @Test
    void licenseFromListFindsLicense() {
        final String id = "id";

        final Map<String, License> licenses = new HashMap<String, License>();
        final License expected = new License(false, "", Collections.emptyList(), id, "url", "name");
        expected.storeIn(licenses);
        addLicenseTo(licenses, "noise");

        final License output = subject.license(new Element("with-license").setAttribute("id", id), licenses);
        assertThat(output).as("Expected license to be found").isEqualTo(expected);
    }

    /**
     * @param licenses
     * @param id
     * @return
     */
    private License addLicenseTo(final Map<String, License> licenses,
            final String id) {
        return new License(false, "", Collections.emptyList(), id, "noise url", "name").storeIn(licenses);
    }

    @Test
    void buildLicenseFromElementWithCopyrightNotice() {
        checkSetCopyrightNotice("Some Copyright Text", "Some Copyright Text");
    }

    @Test
    void buildLicenseFromElementWithCopyrightNoticeTrimSpaces() {
        checkSetCopyrightNotice("  Some Copyright Text  ", "Some Copyright Text");
    }

    /**
     * @param copyrightNotice
     * @param expectCopyrightNotice
     */
    private void checkSetCopyrightNotice(final String copyrightNotice,
            final String expectCopyrightNotice) {
        final String id = "an ID";
        final Map<String, License> licenses = new HashMap<String, License>();
        final Map<String, Organisation> organisations = new HashMap<String, Organisation>();
        addLicenseTo(licenses, id);
        final WithLicense output = subject.withLicense(
                new Element("with-license")
                    .setAttribute("id", id)
                    .addContent(new Element("copyright-notice").setContent(new CDATA(copyrightNotice)))
                , licenses, organisations);
        assertThat(output).as("Expected builder to build").isNotNull();
        assertThat(output.getCopyrightNotice())
            .as("Builder should set copyright notice from xml")
            .isEqualTo(expectCopyrightNotice);
    }

    @Test
    void buildLicenseFromElementNoCopyrightNoticeNoParameters() {
        checkWithElementJustId("some id");
        checkWithElementJustId("id");
        checkWithElementJustId("  some id  ");
        checkWithElementJustId("");
    }

    /**
     * @param id
     */
    private void checkWithElementJustId(final String id) {
        final Map<String, License> licenses = new HashMap<String, License>();
        final Map<String, Organisation> organisations = new HashMap<String, Organisation>();
        final License expected = addLicenseTo(licenses, id);
        final WithLicense output = subject.withLicense(new Element("with-license").setAttribute("id", id), licenses, organisations);
        assertThat(output).as("Expected builder to build").isNotNull();
        assertThat(output.getLicense()).as("Expected builder to find license and set it").isEqualTo(expected);
    }

    @Test
    void buildLicenseWithParametersIsEmptyWhenNoParameters() {
        final Map<String, String> results = subject.parameters(
                new Element("with-license")
                .addContent(new Element("license-parameters")));
        assertThat(results).as("When there are no parameters, map should be empty").isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 7, 11, 101})
    void buildLicenseWithParameters(final int numberOfParameters) {
        checkBuildLicenseWithParameters(numberOfParameters);
    }

    /**
     * @param numberOfParameters
     */
    private void checkBuildLicenseWithParameters(final int numberOfParameters) {
        final Element licenseParametersElement = new Element("license-parameters");
        for (int i=0;i<numberOfParameters; i++) {
            licenseParametersElement
            .addContent(new Element("parameter")
                .addContent(new Element("name").addContent(new CDATA(name(i))))
                .addContent(new Element("value").addContent(new CDATA(value(i)))));
        }
        final Element input = new Element("with-license")
            .addContent(licenseParametersElement);
        final Map<String, String> results =
            subject.parameters(input);
        assertThat(results)
            .as("Expected builder to add one name, value pair per parameter")
            .hasSize(numberOfParameters);
        for (int i=0;i<numberOfParameters;i++) {
            assertThat(results).as("Value indexed by name").containsEntry(name(i), value(i));
        }
    }

    @Test
    void withLicenseBuildWithParameters() {
        for (int i=0;i<128;i++) {
            checkBuildWithLicenseWithParameters(i);
        }
    }

    /**
     * @param numberOfParameters
     */
    private void checkBuildWithLicenseWithParameters(final int numberOfParameters) {
        final String id = "some id";
        final Map<String, License> licenses = new HashMap<String, License>();
        final Map<String, Organisation> organisations = new HashMap<String, Organisation>();
        addLicenseTo(licenses, id);
        final Element licenseParametersElement = new Element("license-parameters");
        for (int i=0;i<numberOfParameters; i++) {
            licenseParametersElement
            .addContent(new Element("parameter")
                .addContent(new Element("name").addContent(new CDATA(name(i))))
                .addContent(new Element("value").addContent(new CDATA(value(i)))));
        }
        final Element input = new Element("with-license").setAttribute("id", id)
            .addContent(licenseParametersElement);
        final Map<String, String> results =
            subject.withLicense(input, licenses, organisations).getParameters();
        assertThat(results)
            .as("Expected builder to add one name, value pair per parameter")
            .hasSize(numberOfParameters);
        for (int i=0;i<numberOfParameters;i++) {
            assertThat(results).as("Value indexed by name").containsEntry(name(i), value(i));
        }
    }

    /**
     * @param i
     * @return
     */
    private String name(int i) {
        return "name" + i;
    }

    /**
     * @param i
     * @return
     */
    private String value(int i) {
        return "value" + i;
    }

    @Test
    void buildLicenseWithParametersThrowsExceptionWhenParameterIsDuplicated() {
        final Element element = new Element("with-license")
            .addContent(new Element("license-parameters")
                .addContent(new Element("parameter")
                    .addContent(new Element("name").addContent(new CDATA("A parameter name")))
                    .addContent(new Element("value").addContent(new CDATA("A parameter value"))))
                .addContent(new Element("parameter")
                    .addContent(new Element("name").addContent(new CDATA("A parameter name")))
                    .addContent(new Element("value").addContent(new CDATA("A parameter value")))));

        assertThatExceptionOfType(DuplicateElementException.class)
            .as("When element contains duplicate definitions of the same parameter, the build should throw an exception")
            .isThrownBy(() -> subject.parameters(element));
    }

    @Test
    void buildCollectWithLicenses() {
        for (int i=0; i<256; i++) {
            checkCollectWithLicenses(i);
        }
    }

    /**
     * @param numberOfWithLicenses
     */
    private void checkCollectWithLicenses(final int numberOfWithLicenses) {
        final String id = "an ID";
        final Map<String, License> licenses = new HashMap<String, License>();
        final Map<String, Organisation> organisations = new HashMap<String, Organisation>();
        final Element parent = new Element("within");

        for(int i=0;i<numberOfWithLicenses;i++) {
            addWithLicense(id + i, licenses, parent);
        }

        final Collection<WithLicense> results = subject.withLicenses(licenses, organisations, parent);
        assertThat(results).as("Builder should build one with-license for each child").hasSize(numberOfWithLicenses);
    }

    /**
     * @param id
     * @param licenses
     * @param parent
     */
    private void addWithLicense(final String id,
            final Map<String, License> licenses, final Element parent) {
        addLicenseTo(licenses, id);
        parent.addContent(new Element("with-license").setAttribute("id", id));
    }
}
