package org.moysha.orderanalytics.exceptions;

public class ProjectNotImplementedException extends UnsupportedOperationException {

    public ProjectNotImplementedException() {
        super("Implement the corresponding application service");
    }
}
