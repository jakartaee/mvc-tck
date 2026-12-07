/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v. 2.0, which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the
 * Eclipse Public License v. 2.0 are satisfied: GNU General Public License,
 * version 2 with the GNU Classpath Exception, which is available at
 * https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 */
package ee.jakarta.tck.mvc.tests.binding.field;

import jakarta.mvc.Models;
import jakarta.mvc.binding.BindingResult;

/**
 * Exposes the outcome of the binding to the view.
 */
final class BindingFieldResult {

    private BindingFieldResult() {
    }

    static String render(Models models, BindingResult bindingResult, Integer age, String name) {
        models.put("allErrors", bindingResult.getAllErrors().size());
        models.put("ageErrors", bindingResult.getErrors("age").size());
        models.put("nameErrors", bindingResult.getErrors("name").size());
        models.put("age", age);
        models.put("name", name);
        return "binding/field/result.jsp";
    }

}
