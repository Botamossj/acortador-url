package com.opp.redirect.rest;

import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.net.URI;
import java.util.logging.Logger;

@Provider
public class FallbackNotFoundMapper implements ExceptionMapper<NotFoundException> {

    private static final Logger LOG = Logger.getLogger(FallbackNotFoundMapper.class.getName());

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(NotFoundException exception) {
        String path = (uriInfo != null && uriInfo.getPath() != null) ? uriInfo.getPath() : "";
        if (path.equals("L") || path.startsWith("L/")) {
            String fb = ShortController.fallbackUrl();
            LOG.info("404 en '" + path + "' -> fallback " + fb);
            return Response.seeOther(URI.create(fb)).build();
        }
        return exception.getResponse();
    }
}

