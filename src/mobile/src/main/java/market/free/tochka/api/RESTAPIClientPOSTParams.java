package market.free.tochka.api;

import java.util.HashMap;


public class RESTAPIClientPOSTParams {

    private HashMap<String, String> parameters;
    private FileAttachment attachment;

    public RESTAPIClientPOSTParams(HashMap<String, String> parameters) {
        this.parameters = parameters;
    }

    public void attachFile(String field, String filename, byte[] content) {
        this.attachment = new FileAttachment(field, filename, content);
    }

    public FileAttachment getAttachment() {
        return attachment;
    }

    public HashMap<String, String> getParameters() {
        return parameters;
    }
}


class FileAttachment {
    private String fileName;
    private String field;
    private byte[] content;


    public FileAttachment(String field, String fileName, byte[] content) {
        this.field = field;
        this.fileName = fileName;
        this.content = content;
    }

    public byte[] getContent() {
        return content;
    }

    public String getFileName() {
        return fileName;
    }

    public String getField() {
        return field;
    }
}