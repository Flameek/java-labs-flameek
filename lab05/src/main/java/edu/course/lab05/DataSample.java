package edu.course.lab05;

public class DataSample {
    private String id;
    private String label;
    private String source;
    private int featureCount;
    
    private SampleStatus status;

     public DataSample(String id, String label, String source, int featureCount, SampleStatus status){
        if (id == null || id.isBlank()){
            throw new IllegalArgumentException("Invalide id");
        }
            this.id = id;

        if (label == null || label.isBlank()){
            throw new IllegalArgumentException("Invalide label");
        }
            this.label = label;

        if (source == null || source.isBlank()){
            throw new IllegalArgumentException("Invalide source");
        }
            this.source = source;

        if (featureCount <= 0){
            throw new IllegalArgumentException("invalid feature count");
        }
            this.featureCount = featureCount;
        
        if (status == null){
            throw new IllegalArgumentException("Invalide status");
        }
            this.status = status;
    }

    public String id(){
        return id;
    }

    public String label(){
        return label;
    }

    public String source(){
        return source;
    }

    public int featureCount(){
        return featureCount;
    }

    public SampleStatus status(){
        return status;
    }


}