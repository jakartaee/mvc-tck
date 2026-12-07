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
package ee.jakarta.tck.mvc.tests.mvc.exception;

import jakarta.inject.Inject;
import jakarta.mvc.Models;
import jakarta.mvc.Viewable;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * Renders a view for {@link ExceptionMapperException}, without declaring a media type.
 */
@Provider
public class ExceptionMapperViewableMapper implements ExceptionMapper<ExceptionMapperException> {

    static final int STATUS = 409;

    static final String HEADER_NAME = "X-Exception-Mapper";

    static final String HEADER_VALUE = "viewable";

    @Inject
    private Models models;

    @Override
    public Response toResponse(ExceptionMapperException exception) {
        models.put("message", exception.getMessage());
        return Response.status(STATUS)
                .header(HEADER_NAME, HEADER_VALUE)
                .entity(new Viewable("exception/error.jsp"))
                .build();
    }

}
