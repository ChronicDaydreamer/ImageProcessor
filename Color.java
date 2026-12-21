package Color;
public class Color{
    int[] rgb;
    public Color(int r, int g, int b){
        int[] rgbArray=new int[3];
        rgbArray[0]=r;
        rgbArray[1]=g;
        rgbArray[2]=b;
        this.rgb=rgbArray;
    }
    public int getR(){
        return this.rgb[0];
    }   
    public int getG(){
        return this.rgb[1];
    }
    public int getB(){
        return this.rgb[2];
    }
    public boolean equals(int r, int g, int b){
        if(r!=this.getR() || g!=this.getG()||b!=this.getB()){
            return false;
        }
        return true;
    }
    public double getDistance(Color other){
        return Math.sqrt(Math.pow(this.getR()-other.getR(),2)+Math.pow(this.getG()-other.getG(),2)+Math.pow(this.getB()-other.getB(),2));
    }
    public double getDistance(int r, int g, int b){
        Color other=new Color(r,g,b);
        return this.getDistance(other);
    }
}
