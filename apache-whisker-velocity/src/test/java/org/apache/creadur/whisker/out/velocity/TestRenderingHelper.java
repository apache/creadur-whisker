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
package org.apache.creadur.whisker.out.velocity;

import static org.apache.creadur.whisker.app.ConfigurationBuilder.aConfiguration;
import static org.assertj.core.api.Assertions.assertThat;

import org.apache.creadur.whisker.model.Descriptor;
import org.apache.creadur.whisker.model.Resource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TestRenderingHelper {

    private static final String A_SOURCE_URL = "http://example.org/sample";

    RenderingHelper subject;

    Resource resourceWithSourceUrl;
    Resource resourceNoSourceUrl;

    Descriptor work;

    @BeforeEach
    void setUp() {
        resourceWithSourceUrl = new Resource("a name", "an:id", A_SOURCE_URL);
        resourceNoSourceUrl = new Resource("a name", "an:id", null);
    }

    @Test
    void sourceWithSourceUrlsConfiguration() {
        subject = new RenderingHelper(work,
                aConfiguration().withSourceURLsInLicense().build());
        assertThat(subject.sourceUrl(resourceWithSourceUrl)).isEqualTo(" from " + A_SOURCE_URL);
    }

    @Test
    void sourceNoSourceUrlsConfiguration() {
        subject = new RenderingHelper(work,
                aConfiguration().noSourceURLsInLicense().build());
        assertThat(subject.sourceUrl(resourceWithSourceUrl)).isEmpty();
    }

    @Test
    void noSourceWithSourceUrlsConfiguration() {
        subject = new RenderingHelper(work,
                aConfiguration().withSourceURLsInLicense().build());
        assertThat(subject.sourceUrl(resourceNoSourceUrl)).isEmpty();
    }

    @Test
    void noSourceNoSourceUrlsConfiguration() {
        subject = new RenderingHelper(work,
                aConfiguration().noSourceURLsInLicense().build());
        assertThat(subject.sourceUrl(resourceNoSourceUrl)).isEmpty();
    }
}
