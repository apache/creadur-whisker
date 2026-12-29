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

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.apache.creadur.whisker.model.ByOrganisation;
import org.apache.creadur.whisker.model.License;
import org.apache.creadur.whisker.model.Organisation;
import org.apache.creadur.whisker.model.WithinDirectory;

import org.jdom2.Element;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JDomBuilderWithDirectoryTest {

    private JDomBuilder subject;

    @BeforeEach
    void setUp() {
        subject = new JDomBuilder();
    }

    @Test
    void buildWithinDirectorySetsLicenses() {
       for(int i=0;i<101;i++) {
           checkWithinLicenses(i);
       }
    }

    private void checkWithinLicenses(final int numberOfOrgs) {
        final Map<String, License> licenses = new HashMap<String, License>();
        final Map<String, Organisation> organisations = new HashMap<String, Organisation> ();
        final Element element = withLicense(numberOfOrgs, licenses);
        final WithinDirectory result = subject.withinDirectory(
                element.setAttribute("dir", "a name"), licenses, organisations);
        assertThat(result).as("Builder should build").isNotNull();
        assertThat(result.getLicenses()).as("Builder should set licenses").hasSize(numberOfOrgs);
    }

    private Element withLicense(int numberOfLicenses,
            final Map<String, License> licenses) {
        final Element element = new Element("within");
        for (int i=0;i<numberOfLicenses;i++) {
            final String idValue = "id" + i;
            element.addContent(new Element("with-license").setAttribute("id", idValue));
            new License(false,"", Collections.emptyList(), idValue, "url" + i, "name" + i).storeIn(licenses);
        }
        return element;
    }

    @Test
    void buildWithinDirectorySetsPublicDomain() {
        for (int i=0;i<101;i++) {
            checkWithinPublicDomain(i);
        }
    }

    private void checkWithinPublicDomain(final int numberOfOrgs) {
        final Map<String, License> licenses = new HashMap<String, License>();
        final Map<String, Organisation> organisations = new HashMap<String, Organisation> ();
        final Element element = withPublicDomain(numberOfOrgs, organisations);
        final WithinDirectory result = subject.withinDirectory(
                element.setAttribute("dir", "a name"), licenses, organisations);
        assertThat(result).as("Builder should build").isNotNull();
        assertThat(result.getPublicDomain()).as("Builder should set public domain").hasSize(numberOfOrgs);
    }

    @Test
    void buildWithinDirectorySetsDirectoryName() {
        final Map<String, License> licenses = new HashMap<String, License>();
        final Map<String, Organisation> organisations = new HashMap<String, Organisation> ();
        final String expected = "a name";
        final WithinDirectory result = subject.withinDirectory(
                new Element("within").setAttribute("dir", expected), licenses, organisations);
        assertThat(result).as("Builder should build").isNotNull();
        assertThat(result.getName()).as("Builder should set name from dir").isEqualTo(expected);
    }

    @Test
    void collectPublicDomainOrgs() {
        for (int i=0;i<256;i++) {
            checkPublicDomainOrg(i);
        }
    }

    private void checkPublicDomainOrg(int numberOfOrgs) {
        final Map<String, Organisation> organisations = new HashMap<String, Organisation> ();
        final Element element = withPublicDomain(numberOfOrgs, organisations);
        final Collection<ByOrganisation> results = subject.publicDomain(
                organisations,
                element);
        assertThat(results).as("Expected one organisation per child of public domain").hasSize(numberOfOrgs);
    }

    private Element withPublicDomain(int numberOfOrgs,
            final Map<String, Organisation> organisations) {
        final Element publicDomain = new Element("public-domain");
        for (int i=0;i<numberOfOrgs;i++) {
            final String idValue = "id" + i;
            publicDomain.addContent(new Element("by-organisation").setAttribute("id", idValue));
            new Organisation(idValue, "name" + i, "url" + i).storeIn(organisations);
        }
        return new Element("within").addContent(publicDomain);
    }
}
