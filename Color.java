package Color;
public class Color{
    int[] rgb;

    /*
    Constructor for a color object, which contains a size 3 int array which stores the rgb info of a color
    */
    public Color(int r, int g, int b){
        int[] rgbArray=new int[3];
        rgbArray[0]=r;
        rgbArray[1]=g;
        rgbArray[2]=b;
        this.rgb=rgbArray;
    }
    /*
    getter method for red
    */
    public int getR(){
        return this.rgb[0];
    }   
    /*
    getter method for green
    */
    public int getG(){
        return this.rgb[1];
    }
    /*
    getter method for blue
    */
    public int getB(){
        return this.rgb[2];
    }

    /*
    Returns whether 2 colors are the same by checking to make sure each rgb value is equal
    */
    public boolean equals(Color other){
        if(other.getR()!=this.getR() || other.getG()!=this.getG()||other.getB()!=this.getB()){
            return false;
        }
        return true;
    }
    /*
    same as previous method, but for given rgb values
    */
    public boolean equals(int r, int g, int b){
        Color other=new Color(r,g,b);
        return equals(other);
    }
    /*
    returns the euclidean distance between 2 colors
    */
    public double getDistance(Color other){
        return Math.sqrt(Math.pow(this.getR()-other.getR(),2)+Math.pow(this.getG()-other.getG(),2)+Math.pow(this.getB()-other.getB(),2));
    }
    /*
    same as previous method, but for given rgb values
    */
    public double getDistance(int r, int g, int b){
        Color other=new Color(r,g,b);
        return this.getDistance(other);
    }
}
