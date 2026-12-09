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
package ee.jakarta.tck.mvc.tests.binding.haserrors;

import jakarta.inject.Inject;
import jakarta.mvc.Controller;
import jakarta.mvc.Models;
import jakarta.mvc.binding.BindingResult;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import java.util.function.Supplier;

/**
 * Calls the <code>hasErrors</code> methods of {@link BindingResult} and exposes the outcome
 * to the view, next to the values of <code>isFailed()</code> and <code>getErrors(String)</code>
 * they must agree with. The {@link BindingResult} itself is also passed to the view, so the
 * view can call <code>hasErrors(String)</code> using Expression Language.
 */
@Controller
@Path("binding/has-errors")
public class BindingHasErrorsController {

    static final String UNKNOWN_PARAM = "this-parameter-does-not-exist";

    @Inject
    private Models models;

    @Inject
    private BindingResult bindingResult;

    @POST
    public String submit(@BeanParam @Valid BindingHasErrorsForm form) {

        models.put("isFailed", bindingResult.isFailed());
        models.put("hasErrors", bindingResult.hasErrors());

        models.put("ageGetErrorsEmpty", bindingResult.getErrors("age").isEmpty());
        models.put("ageHasErrors", bindingResult.hasErrors("age"));
        models.put("nameGetErrorsEmpty", bindingResult.getErrors("name").isEmpty());
        models.put("nameHasErrors", bindingResult.hasErrors("name"));
        models.put("unknownHasErrors", bindingResult.hasErrors(UNKNOWN_PARAM));

        models.put("getErrorsNull", outcome(() -> bindingResult.getErrors(null)));
        models.put("hasErrorsNull", outcome(() -> bindingResult.hasErrors(null)));

        models.put("bindingResult", bindingResult);

        return "binding/haserrors/result.jsp";

    }

    /**
     * Reports the name of the exception thrown by the call, or <code>none</code> if it
     * returned normally, so the test fails with a clear assertion.
     */
    private static String outcome(Supplier<?> call) {
        try {
            call.get();
            return "none";
        } catch (RuntimeException e) {
            return e.getClass().getName();
        }
    }

}
