package project.implementations;

import network.Common;
import network.DatastoreServiceOuterClass;
import project.Job;
import project.ResponseCode;
import project.network.Delimiters;
import project.network.InputSource;
import project.network.OutputDestination;


public final class ProtoMapper {
    private ProtoMapper() {
    }

    public static Job toDomain(DatastoreServiceOuterClass.Job p) {
        InputSource in = null;
        if (p.hasInputSource() && p.getInputSource().hasFilePath()) {
            in = new InputSource(p.getInputSource().getFilePath());
        }
        OutputDestination out = null;
        if (p.hasOutputDestination() && p.getOutputDestination().hasFilePath()) {
            out = new OutputDestination(p.getOutputDestination().getFilePath());
        }
        Delimiters delim = null;
        if (p.hasDelimiters() && p.getDelimiters().hasChar()
            && !p.getDelimiters().getChar().isEmpty()) {
            delim = new Delimiters(p.getDelimiters().getChar().charAt(0));
        }
        return new Job(in, out, delim);
    }

    public static DatastoreServiceOuterClass.Job toProto(Job j) {
        DatastoreServiceOuterClass.Job.Builder b = DatastoreServiceOuterClass.Job.newBuilder();
        if (j.getInputSource() != null) {
            b.setInputSource(Common.InputSource.newBuilder()
                .setFilePath(j.getInputSource().getFilePath()));
        }
        if (j.getOutputDestination() != null) {
            b.setOutputDestination(Common.OutputDestination.newBuilder()
                .setFilePath(j.getOutputDestination().getFilePath()));
        }
        if (j.getDelim() != null) {
            b.setDelimiters(Common.Delimiters.newBuilder()
                .setChar(String.valueOf(j.getDelim().getCharacter())));
        }
        return b.build();
    }

    public static Common.ResponseCode toProto(ResponseCode c) {
        if (c == null) {
            return Common.ResponseCode.INTERNAL_ERROR;
        }
        try {
            return Common.ResponseCode.valueOf(c.name());
        } catch (IllegalArgumentException e) {
            return Common.ResponseCode.INTERNAL_ERROR;
        }
    }

    public static ResponseCode toDomain(Common.ResponseCode c) {
        try {
            return ResponseCode.valueOf(c.name());   // also catches UNRECOGNIZED
        } catch (IllegalArgumentException e) {
            return ResponseCode.INTERNAL_ERROR;
        }
    }
}
