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

import java.time.Year;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import org.apache.creadur.whisker.model.License;
import org.apache.creadur.whisker.model.Organisation;
import org.apache.creadur.whisker.model.WithinDirectory;
import org.jdom2.CDATA;
import org.jdom2.Document;
import org.jdom2.Element;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JDomBuilderWorkTest {

    private JDomBuilder subject;

    @BeforeEach
    void setUp() {
        subject = new JDomBuilder();
    }

    @Test
    void mapNoticesIsEmptyWhenDocumentHasNoNotices() {
        final Map<String, String> results = subject.mapNotices(new Document().setRootElement(new Element("manifest")));
        assertThat(results).as("Should be empty when no licenses present").isEmpty();
    }

    @Test
    void mapNoticesExpectedToBeImmutable() {
        final Map<String, String> results =
            subject.mapNotices(new Document().setRootElement(new Element("manifest")));
        assertThat(results).as("Expected builder to build something").isNotNull();

        assertThatExceptionOfType(UnsupportedOperationException.class)
            .as("Expected map to be immutable")
            .isThrownBy(() -> results.put("whatever", "next"));
    }

    @Test
    void mapNoticesFindsNoticesDefinedInDocument() {
        for (int i=0; i<256; i++) {
            checkMapNoticesWith(i);
        }
    }

    /**
     * @param numberOfLicenses
     */
    private void checkMapNoticesWith(final int numberOfLicenses) {
        final String baseId = "ID";
        final String baseText = "Rhubarb Rhubarb";
        final Document in = new Document();
        final Element licenses = new Element("notices");
        in.setRootElement(new Element("manifest").addContent(licenses));
        for (int i=0;i<numberOfLicenses;i++) {
            licenses.addContent(
                    new Element("notice").setAttribute("id", combine(baseId, i)).addContent(new CDATA(combine(baseText, i))));
        }
        final Map<String, String> results = subject.mapNotices(in);
        assertThat(results).as("One license in map for each in the document").hasSize(numberOfLicenses);
        for (int i=0;i<numberOfLicenses;i++) {
            assertThat(results).as("Expected correct notice to be stored")
                .containsEntry(combine(baseId, i), combine(baseText, i));
        }
    }

    @Test
    void mapLicensesIsEmptyWhenDocumentHasNoLicenses() {
        final Map<String, License> results = subject.mapLicenses(new Document().setRootElement(new Element("manifest")));
        assertThat(results).as("Should be empty when no licenses present").isEmpty();
    }

    @Test
    void mapLicensesExpectedToBeImmutable() {
        final Map<String, License> results =
            subject.mapLicenses(new Document().setRootElement(new Element("manifest")));
        assertThat(results).as("Expected builder to build something").isNotNull();
        final License value = new License(true, "", new ArrayList<String>(), "", "", "");

        assertThatExceptionOfType(UnsupportedOperationException.class)
            .as("Expected map to be immutable")
            .isThrownBy(() -> results.put("whatever", value));
    }

    @Test
    void mapLicensesFindsLicensesDefinedInDocument() {
        for (int i=0; i<256; i++) {
            checkMapLicensesWith(i);
        }
    }

    /**
     * @param numberOfLicenses
     */
    private void checkMapLicensesWith(final int numberOfLicenses) {
        final String baseId = "ID";
        final String baseName = "Name";
        final Document in = new Document();
        final Element licenses = new Element("licenses");
        in.setRootElement(new Element("manifest").addContent(licenses));
        for (int i=0;i<numberOfLicenses;i++) {
            licenses.addContent(
                    new Element("license").setAttribute("id", combine(baseId, i)).setAttribute("name", combine(baseName, i)));
        }
        final Map<String, License> results = subject.mapLicenses(in);
        assertThat(results).as("One license in map for each in the document").hasSize(numberOfLicenses);
        for (int i=0;i<numberOfLicenses;i++) {
            final License next = results.get(combine(baseId, i));
            assertThat(next).as("Expected organisation to be stored").isNotNull();
            assertThat(next.getName()).as("Expected correct name to be stored").isEqualTo(combine(baseName, i));
        }
    }

    @Test
    void mapOrganisationsIsEmptyWhenDocumentHasNoOrganisations() {
        final Map<String, Organisation> results =
            subject.mapOrganisations(new Document().setRootElement(new Element("manifest")));
        assertThat(results).as("Expected builder to build empty map when document has no documents").isEmpty();
    }

    @Test
    void mapOrganisationsExpectedToBeImmutable() {
        final Map<String, Organisation> results =
            subject.mapOrganisations(new Document().setRootElement(new Element("manifest")));
        assertThat(results).as("Expected builder to build something").isNotNull();
        final Organisation value = new Organisation("", "", "");

        assertThatExceptionOfType(UnsupportedOperationException.class)
            .as("Expected map to be immutable")
            .isThrownBy(() -> results.put("whatever", value));
    }

    @Test
    void mapOrganisationsFindOrganisationDefinedInDocument() {
        for (int i=1;i<256;i++) {
            checkMapOrganisationsWith(i);
        }
    }

    /**
     * @param numberOfOrganisations
     */
    private void checkMapOrganisationsWith(final int numberOfOrganisations) {
        final String baseId = "ID";
        final String baseName = "Name";
        final Document in = new Document();
        final Element organisations = new Element("organisations");
        in.setRootElement(new Element("manifest").addContent(organisations));
        for (int i=0;i<numberOfOrganisations;i++) {
            organisations.addContent(
                    new Element("organisation").setAttribute("id", combine(baseId, i)).setAttribute("name", combine(baseName, i)));
        }
        final Map<String, Organisation> results = subject.mapOrganisations(in);
        assertThat(results).as("One organisation in map for each in the document").hasSize(numberOfOrganisations);
        for (int i=0;i<numberOfOrganisations;i++) {
            final Organisation next = results.get(combine(baseId, i));
            assertThat(next).as("Expected organisation to be stored").isNotNull();
            assertThat(next.getName()).as("Expected correct name to be stored").isEqualTo(combine(baseName, i));
        }
    }

    /**
     * @param base
     * @param i
     * @return
     */
    private String combine(String base, int i) {
        return base + i;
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
    void primaryLicense() {
        final String id = "The primary ID";
        final Map<String, License> licenses = new HashMap<String, License> ();
        final License expected = new License(false, "", Collections.emptyList(), id, "url", "name");
        expected.storeIn(licenses);
        addLicenseTo(licenses, "noise");
        final License result = subject.primaryLicense(new Document().setRootElement(new Element("manifest").
                addContent(new Element("primary-license").setAttribute("id", id))), licenses);
        assertThat(result).as("Builder should find primary licenser").isEqualTo(expected);
    }

    @Test
    void noPrimaryCopyright() {
        final String primaryCopyrightNotice = subject.primaryCopyrightNotice(new Document().setRootElement(new Element("manifest").
                addContent(new Element("primary-license").setAttribute("id", "The primary ID"))));
        assertThat(primaryCopyrightNotice).as("Builder should only set primary copyright when present").isNull();
    }

    @Test
    void primaryCopyright() {
        final String copyrightNoticeSet = "Some Copyright Claim";
        final String result = subject.primaryCopyrightNotice(new Document().setRootElement(new Element("manifest").
                addContent(
                        new Element("primary-license").setAttribute("id", "The primary ID")
                        .addContent(
                                new Element("copyright-notice").addContent(copyrightNoticeSet)))));
        assertThat(result).as("Builder should set primary copyright notice").isEqualTo(copyrightNoticeSet);
    }

    @Test
    void buildPrimaryCopyright() {
        final String copyrightNoticeSet = "Some Copyright Claim";
        final String result = subject.build(new Document().setRootElement(
                new Element("manifest")
                    .addContent(
                            new Element("licenses").addContent(
                                    new Element("license").setAttribute("id", "The primary ID")))
                    .addContent(
                        new Element("primary-license").setAttribute("id", "The primary ID")
                        .addContent(
                                new Element("copyright-notice").addContent(copyrightNoticeSet))))
                                ).getPrimaryCopyrightNotice();
        assertThat(result).as("Builder should set primary copyright notice").isEqualTo(copyrightNoticeSet);
    }

    @Test
    void throwsMissingIDExceptionWhenPrimaryLicenseMissing() {
        final Document document = new Document().setRootElement(new Element("manifest").
                addContent(new Element("primary-license").setAttribute("id", "The primary ID")));
        final Map<String, License> licenses = new HashMap<String, License> ();
        addLicenseTo(licenses, "noise");

        assertThatExceptionOfType(MissingIDException.class)
            .as("Expected exception when the primary license is missing")
            .isThrownBy(() -> subject.primaryLicense(document, licenses));
    }

    @Test
    void primaryNoticeFindsNoticeText() {
        final String noticeText = "Some sort of notice";
        final String result = subject.primaryNotice(new Document().setRootElement(
                new Element("manifest").addContent(
                        new Element("primary-notice").addContent(new CDATA(noticeText)))));
        assertThat(result).as("Expected builder to find the text of the primary notice element").isEqualTo(noticeText);
    }

    @Test
    void primaryNoticeIsNullWhenThereIsNoNoticeText() {
        final String result = subject.primaryNotice(new Document().setRootElement(
                new Element("manifest")));
        assertThat(result).as("When there is no primary notice, expect null").isNull();
    }

    @Test
    void primaryNoticeSubstitutesYearInNoticeText() {
        final String noticeBaseText = "Some sort of notice";
        final String result = subject.primaryNotice(new Document().setRootElement(
                new Element("manifest").addContent(
                        new Element("primary-notice").addContent(new CDATA(noticeBaseText + "${year}")))));
        assertThat(result)
            .as("Expected builder to find the text of the primary notice element")
            .isEqualTo(noticeBaseText + Year.now());
    }

    @Test
    void findPrimaryOrganisationIdReturnsNullWhenOrganisationUnset() {
        final String result = subject.primaryOrganisationId(new Document().setRootElement(new Element("manifest")));
        assertThat(result).as("Primary organisation is optional, and null should be returned when unset").isNull();
    }

    @Test
    void findPrimaryOrganisationIdWhenSet() {
        final String idValue = "An ID value";
        final String result = subject.primaryOrganisationId(
                new Document().setRootElement(
                        new Element("manifest").addContent(
                                new Element("primary-organisation").setAttribute("id", idValue))));
        assertThat(result).as("When set, builder should find value").isEqualTo(idValue);
    }

    @Test
    void collectContentsReturneEmptyWhenDocumentHasNoContents() {
        final Collection<WithinDirectory> results = subject.collectContents(
                new Document().setRootElement(new Element("manifest")), new HashMap<String, License>(),
                new HashMap<String, Organisation>());
        assertThat(results).as("Collection should be empty when there are no contents").isEmpty();
    }

    @Test
    void collectDirectoriesDefinedInDocument() {
        for (int i=1;i<256;i++) {
            checkCollectDirectoriesWith(i);
        }
    }

    /**
     * @param numberOfDirectories
     */
    private void checkCollectDirectoriesWith(final int numberOfDirectories) {
        final String baseDir = "/dir/path";
        final Document in = new Document();
        final Element rootElement = new Element("manifest");
        in.setRootElement(rootElement);
        for (int i=0;i<numberOfDirectories;i++) {
            rootElement.addContent(
                    new Element("within").setAttribute("dir", combine(baseDir, i)));
        }
        final Collection<WithinDirectory> results = subject.collectContents(in, new HashMap<String, License>(),
                new HashMap<String, Organisation>());
        assertThat(results).as("One organisation in map for each in the document").hasSize(numberOfDirectories);
        final Collection<String> dirNames = new HashSet<String>();
        for (final WithinDirectory within:results) {
            dirNames.add(within.getName());
        }
        for (int i=0;i<numberOfDirectories;i++) {
            assertThat(dirNames).contains(combine(baseDir, i));
        }
    }

    @Test
    void collectDirectoriesThrowsDuplicateElementExceptionWhenDirAttributeDuplicated() {
        final String dir = "duplicate/path";
        final Document document = new Document().setRootElement(
                new Element("manifest")
                    .addContent(new Element("within").setAttribute("dir", dir))
                    .addContent(new Element("within").setAttribute("dir", dir)));
        final Map<String, License> licenses = Collections.emptyMap();
        final Map<String, Organisation> organisations = Collections.emptyMap();

        assertThatExceptionOfType(DuplicateElementException.class)
            .as("Collect should throw a DuplicateElementException when dir names are not unique")
            .isThrownBy(() -> subject.collectContents(document, licenses, organisations));
    }
}
