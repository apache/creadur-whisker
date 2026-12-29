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
package org.apache.creadur.whisker.it;


import static org.apache.commons.collections4.CollectionUtils.forAllDo;

import java.util.Collection;

public class ReportClosure extends CheckClosure {

    private final Results results;

    public ReportClosure(Results results) {
        super();
        this.results = results;
    }

    @Override
    public void execute(final Check check) {
        check.report(results);
    }

    public Results report(Collection<Check> checks) {
        forAllDo(checks, this);
        return results;
    }
}
