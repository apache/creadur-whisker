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

import org.apache.creadur.whisker.model.ByOrganisation;
import org.apache.creadur.whisker.model.Organisation;
import org.apache.creadur.whisker.model.Resource;
import org.jdom2.Element;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class JDomBuilderByOrganisationTest {
    private JDomBuilder subject;

    @BeforeEach
    void setUp() {
        subject = new JDomBuilder();
    }

    @Test
    void buildResourcesFromNoResources() {
        final Collection<Resource> results = subject.collectResources(new Element("by-organisation"));
        assertThat(results).as("Expected collection to be empty").isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4})
    void collectResourcesNumbered(final int numberOfResources) {
        checkCollectResourcesNumbered(numberOfResources);
    }

    @Test
    void organisationByIdThrowsIllegalArgumentWhenOrganisationsEmpty() {
        final Element element = new Element("by-organisation").setAttribute("id", "some id");
        final Map<String, Organisation> organisations = Collections.emptyMap();

        assertThatExceptionOfType(MissingIDException.class)
            .as("Expected exception when organisation isn't found in map")
            .isThrownBy(() -> subject.organisation(element, organisations));
    }

    @Test
    void organisationByIdThrowsIllegalArgumentWhenOrganisationsMissing() {
        final Element element = new Element("by-organisation").setAttribute("id", "some id");
        final HashMap<String, Organisation> map = new HashMap<String, Organisation>();
        new Organisation("BOGUS", "name", "url").storeIn(map);
        final Map<String, Organisation> organisations = Collections.unmodifiableMap(map);

        assertThatExceptionOfType(MissingIDException.class)
            .as("Expected exception when organisation isn't found in map")
            .isThrownBy(() -> subject.organisation(element, organisations));
    }

    @Test
    void organisationByIdFindsOrganisationsPresent() {
        final String idValue = "some id";
        final HashMap<String, Organisation> map = new HashMap<String, Organisation>();
        final Organisation expected = new Organisation(idValue, "name", "url");
        expected.storeIn(map);
        assertThat(subject.organisation(
                new Element("by-organisation").setAttribute("id", idValue),
                Collections.unmodifiableMap(map)))
            .as("Expected organisation with matching ID to be found")
            .isEqualTo(expected);
    }

    @ParameterizedTest
    @ValueSource(ints = {3, 5, 10})
    void byOrganisationBuildsFromOrganisationAndElementWithChildResources(final int numberOfChildResources) {
        checkOrganisationAndElementBuild(numberOfChildResources);
    }

    /**
     * @param numberOfChildResources
     */
    private void checkOrganisationAndElementBuild(
            final int numberOfChildResources) {
        final Element byOrganisation = withChildResources(numberOfChildResources);
        final String idValue = "some id";
        final Organisation input = new Organisation(idValue, "name", "url");
        final ByOrganisation result = subject.byOrganisation(byOrganisation, input);
        assertThat(result).as("Expected builder to build").isNotNull();
        assertThat(result.getResources())
            .as("Expected number of resources built matches children")
            .hasSize(numberOfChildResources);
        assertThat(result.getOrganisation()).as("Expected organisation to be set to input").isEqualTo(input);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 5, 10})
    void byOrganisationBuildsFromMapAndElementWithChildResources(final int numberOfChildResources) {
        checkElementAndMapBuild(numberOfChildResources);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 5, 7})
    void byOrganisationCollectiveWithChildren(final int numberOfChildren) {
        checkCollectByOrganisations(numberOfChildren);
    }

    /**
     * @param numberOfChildren
     */
    private void checkCollectByOrganisations(final int numberOfChildren) {
        final Element parent = new Element("with-license");
        final String idValue = "some id";
        final HashMap<String, Organisation> map = new HashMap<String, Organisation>();
        for (int i=0;i<numberOfChildren;i++) {
            final String nextIdValue = idValue + i;
            parent.addContent(withChildResources(10, nextIdValue));
            new Organisation(nextIdValue, "name" + i, "url").storeIn(map);
        }
        final Collection<ByOrganisation> results = subject.collectByOrganisations(parent, map);
        assertThat(results).as("Expected an by-organisation in collection per child").hasSize(numberOfChildren);
    }

    @Test
    void byOrganisationEmptyCollective() {
        final Element parent = new Element("with-license");
        final Organisation input = new Organisation("id", "name", "url");
        final HashMap<String, Organisation> map = new HashMap<String, Organisation>();
        input.storeIn(map);
        final Collection<ByOrganisation> results = subject.collectByOrganisations(parent, map);
        assertThat(results).as("No children so expected an empty collection").isEmpty();
    }

    @Test
    void byOrganisationCollectiveUnmodifiable() {
        final Element parent = new Element("with-license");
        final Organisation input = new Organisation("id", "name", "url");
        final HashMap<String, Organisation> map = new HashMap<String, Organisation>();
        input.storeIn(map);
        final Collection<ByOrganisation> results = subject.collectByOrganisations(parent, map);
        assertThat(results).as("Builder should build something").isNotNull();

        assertThatExceptionOfType(UnsupportedOperationException.class)
            .as("Expected collection to be unmodifiable")
            .isThrownBy(results::clear);
    }

    /**
     * @param numberOfChildResources
     */
    private void checkElementAndMapBuild(final int numberOfChildResources) {
        final Element byOrganisation = withChildResources(numberOfChildResources);
        final String idValue = "some id";
        final Organisation input = new Organisation(idValue, "name", "url");
        final HashMap<String, Organisation> map = new HashMap<String, Organisation>();
        input.storeIn(map);
        final ByOrganisation result = subject.byOrganisation(byOrganisation, map);
        assertThat(result).as("Expected builder to build").isNotNull();
        assertThat(result.getResources())
            .as("Expected number of resources built matches children")
            .hasSize(numberOfChildResources);
        assertThat(result.getOrganisation()).as("Expected organisation to be set to input").isEqualTo(input);
    }

    /**
     * @param numberOfResources
     */
    private void checkCollectResourcesNumbered(final int numberOfResources) {
        final Collection<Resource> results = subject.collectResources(withChildResources(numberOfResources));
        assertThat(results).as("Expected one resource per child").hasSize(numberOfResources);
    }

    /**
     * @return
     */
    private Element withChildResources(int children) {
        return withChildResources(children, "some id");
    }

    /**
     * @param children
     * @param idValue
     * @return
     */
    private Element withChildResources(int children, final String idValue) {
        final Element result = new Element("by-organisation").setAttribute("id", idValue);
        for (int i=0;i<children;i++) {
                result.addContent(new Element("resource").setAttribute("name", "name" + i))
                .addContent(new Element("whatever"));
        }
        return result;
    }
}
