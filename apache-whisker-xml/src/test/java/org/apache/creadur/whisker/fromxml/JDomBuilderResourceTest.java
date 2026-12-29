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

import org.apache.creadur.whisker.model.Resource;

import org.jdom2.Element;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class JDomBuilderResourceTest {

    private JDomBuilder subject;

    @BeforeEach
    void setUp() {
        subject = new JDomBuilder();
    }

    @Test
    void buildResourceWithNameNoticeAndSourceTrimsSpacesBeforeValue() {
        checkResourceBuild(" name", "name",
                "  notice", "notice",
                "   source", "source");
    }

    @Test
    void buildResourceWithNameNoticeAndSourceTrimsSpaces() {
        checkResourceBuild(" name   ", "name",
                "  notice    ", "notice", "  " +
                "   source   ", "source");
    }

    @Test
    void buildResourceWithNameNoticeAndSourceTrimsSpacesAfterValue() {
        checkResourceBuild("name   ", "name",
                "notice    ", "notice", "  " +
                "source   ", "source");
    }

    @Test
    void buildResourceWithNameNoticeAndSourceTrimsWithSpacesInValue() {
        checkResourceBuild(" n  ame   ", "n  ame",
                "  not ic e    ", "not ic e", "  " +
                "sour  ce   ", "sour  ce");
    }

    @ParameterizedTest
    @CsvSource({
        "a name, a notice, some source",
        "name, notice, source",
        "NAME, NOTICE, SOURCE"
    })
    void buildResourceWithNameNoticeAndSource(final String name, final String notice, final String source) {
        checkResourceBuildWithoutSurroundingSpace(name, notice, source);
    }

    @Test
    void throwsIllegalArgumentWhenElementIsNotResource() {
        final Element element = new Element("bogus")
            .setAttribute("name", "name")
            .setAttribute("notice", "notice")
            .setAttribute("source", "source");

        assertThatExceptionOfType(UnexpectedElementException.class)
            .as("Expected exception when element is not named 'resource'")
            .isThrownBy(() -> subject.resource(element));
    }

    /**
     * @param nameValue
     * @param noticeValue
     * @param sourceValue
     */
    private void checkResourceBuildWithoutSurroundingSpace(
            final String nameValue, final String noticeValue,
            final String sourceValue) {
        final String expectedNameValue = nameValue;
        final String expectedNoticeValue = noticeValue;
        final String expectedSourceValue = sourceValue;

        checkResourceBuild(nameValue, expectedNameValue, noticeValue,
                expectedNoticeValue, sourceValue, expectedSourceValue);
    }

    /**
     * @param nameValue
     * @param expectedNameValue
     * @param noticeValue
     * @param expectedNoticeValue
     * @param sourceValue
     * @param expectedSourceValue
     */
    private void checkResourceBuild(final String nameValue,
            final String expectedNameValue, final String noticeValue,
            final String expectedNoticeValue, final String sourceValue,
            final String expectedSourceValue) {
        final Resource result = subject.resource(
                new Element("resource")
                    .setAttribute("name", nameValue)
                    .setAttribute("notice", noticeValue)
                    .setAttribute("source", sourceValue));
        assertThat(result).as("Expected builder to build").isNotNull();
        assertThat(result.getName()).as("Name value set from xml attribute").isEqualTo(expectedNameValue);
        assertThat(result.getNoticeId()).as("Notice value set from xml attribute").isEqualTo(expectedNoticeValue);
        assertThat(result.getSource()).as("Source value set from xml attribute").isEqualTo(expectedSourceValue);
    }
}
