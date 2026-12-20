/*
 *  The MIT License
 *
 *  Copyright 2010 Sony Ericsson Mobile Communications. All rights reserved.
 *
 *  Permission is hereby granted, free of charge, to any person obtaining a copy
 *  of this software and associated documentation files (the "Software"), to deal
 *  in the Software without restriction, including without limitation the rights
 *  to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 *  copies of the Software, and to permit persons to whom the Software is
 *  furnished to do so, subject to the following conditions:
 *
 *  The above copyright notice and this permission notice shall be included in
 *  all copies or substantial portions of the Software.
 *
 *  THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 *  IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 *  FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 *  AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 *  LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 *  OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 *  THE SOFTWARE.
 */
package com.sonyericsson.rebuild;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hudson.model.FreeStyleBuild;
import hudson.model.FreeStyleProject;
import hudson.model.ParameterDefinition;
import hudson.model.ParameterValue;
import hudson.model.ParametersAction;
import hudson.model.ParametersDefinitionProperty;
import hudson.model.StringParameterDefinition;
import hudson.model.StringParameterValue;
import net.sf.json.JSONException;
import net.sf.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;
import org.kohsuke.stapler.StaplerRequest2;

@WithJenkins
class RebuildParameterValueTest {

    private static final class TestsSelectorLikeParameterDefinition extends StringParameterDefinition {
        private TestsSelectorLikeParameterDefinition(String name) {
            super(name, "default", "Choosing tests");
        }

        @Override
        public ParameterValue createValue(StaplerRequest2 req, JSONObject jo) {
            if (!jo.has("selectedTests")) {
                throw new JSONException("JSONObject[\"selectedTests\"] not found.");
            }
            return createValue(jo.getString("selectedTests"));
        }
    }

    @Test
    void simpleParameterDefinitionFallsBackToStandardValueField(JenkinsRule j) throws Exception {
        FreeStyleProject project = j.createFreeStyleProject();
        ParameterDefinition definition = new TestsSelectorLikeParameterDefinition("selectedTests");
        ParametersDefinitionProperty property = new ParametersDefinitionProperty(definition);
        project.addProperty(property);
        FreeStyleBuild build = project.scheduleBuild2(
                        0,
                        new ParametersAction(new StringParameterValue("selectedTests", "old")))
                .get();
        RebuildAction action = build.getAction(RebuildAction.class);
        assertNotNull(action);

        JSONObject jo = new JSONObject();
        jo.put("name", "selectedTests");
        jo.put("value", "new");

        ParameterValue value = action.getParameterValue(
                property, "selectedTests", build.getAction(ParametersAction.class), null, jo);

        assertTrue(value instanceof StringParameterValue);
        StringParameterValue stringValue = StringParameterValue.class.cast(value);
        assertEquals("new", stringValue.value);
    }
}
