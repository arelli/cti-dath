package com.ctidath.dataContainers.STIXobjects;

public class STIXObject {
    public String id;
    public String spec_version;
    // for now, just to group STIX objects together
    // TODO: populate according to STIx 2.1 specification

    public String toJSONString(){  // to be overridden! leave as is.
        return null;
    }
}
