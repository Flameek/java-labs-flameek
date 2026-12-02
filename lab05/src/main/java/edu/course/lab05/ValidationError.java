package edu.course.lab05;

public final class ValidationError {
    private int lineNumber;
    private String field;
    private String message;

    public ValidationError(int lineNumber, String field, String message){
        if (lineNumber <= 0){
            throw new IllegalArgumentException("Invalid line number");
        }
        this.lineNumber = lineNumber;

        if (field == null || field.isBlank()){
            throw new IllegalArgumentException("Invalid field");
        }

        this.field = field;

        if (message == null || message.isBlank()){
            throw new IllegalArgumentException("Invalid message");
        }

        this.message = message;
    }
        public int lineNumber(){
            return lineNumber;
        }

        public String field(){
            return field;
        }

        public String message(){
            return message;
        }


}
