import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Objects;
import javax.imageio.ImageIO;

public class Pixelizer {
    BufferedImage ogImage;
    int[][][] colorList;
    Color[] newColorList;
    public Pixelizer(String path){
        this.colorList=new int[256][256][256];
        this.imageReader(path);
        for(int x=0;x<this.ogImage.getWidth();x++){
            for(int y=0;y<this.ogImage.getHeight();y++){
                //counting all the colors in this image for use by other methods
                int pixelValue = this.ogImage.getRGB(x, y);
                int a=(pixelValue >> 24) & 0xFF;
                int r=(pixelValue >> 16) & 0xFF;
                int g=(pixelValue >> 8) & 0xFF;
                int b=pixelValue & 0xFF;
                this.colorList[r][g][b]+=1;
            }
        }
    }
    /*
    This method reads in a file and then creates and assigns a BufferedImage object to be used later
    */
    public final void imageReader(String path){
        try {
            File inputFile = new File(path);
            BufferedImage image = ImageIO.read(inputFile);
            this.ogImage=image;
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /*This method reduces the current image's resolution by incrementing pixel by pixel, calculating the average of each color for the given square, and then
    assigning the average colors to a new smaller bufferedImage object*/
    public void reduceResolution(int stepSize){
        BufferedImage newImage = new BufferedImage(this.ogImage.getWidth()/stepSize, this.ogImage.getHeight()/stepSize, BufferedImage.TYPE_INT_RGB);
        for(int y=stepSize-1;y<this.ogImage.getHeight();y+=stepSize){
            for(int x=stepSize-1;x<this.ogImage.getWidth();x+=stepSize){ 
                int a = 0;
                int r = 0;
                int g = 0;
                int b = 0;
                for(int i=0;i<stepSize;i++){
                    for(int j=0;j<stepSize;j++){
                        int pixelValue = this.ogImage.getRGB(x, y);
                        a+=(pixelValue >> 24) & 0xFF;
                        r+=(pixelValue >> 16) & 0xFF;
                        g+=(pixelValue >> 8) & 0xFF;
                        b+=pixelValue & 0xFF;

                        
                    }
                }
                a=a/(stepSize*stepSize);
                r=r/(stepSize*stepSize);
                g=g/(stepSize*stepSize);
                b=b/(stepSize*stepSize);
                int rgbValue = (a << 24) | (r << 16) | (g << 8) | b;
                newImage.setRGB(x/(stepSize), y/(stepSize), rgbValue);
            }
        }  
        this.ogImage=newImage;
    }

    /*
    This method writes the current BufferedImage object to a png file
     */
    public void imageToPNG(){
        try{
            File outputFile = new File("output.png");
            ImageIO.write(this.ogImage,"PNG",outputFile);

        }catch(IOException e){
            System.out.println("error saving to file");
        }
    }

    /*
    This method converts the ogImage to greyscale by averaging all colors of a given pixel, and then assigning each rgb value to the average
    */
    public void toGreyscale(){
        for(int y=0;y<this.ogImage.getHeight();y+=1){
            for(int x=0;x<this.ogImage.getWidth();x+=1){ 
                int pixelValue = this.ogImage.getRGB(x, y);
                int a=(pixelValue >> 24) & 0xFF;
                int r=(pixelValue >> 16) & 0xFF;
                int g=(pixelValue >> 8) & 0xFF;
                int b=pixelValue & 0xFF;

                int averageRGB=(r+g+b)/3;
                a=averageRGB;
                r=averageRGB;
                g=averageRGB;
                b=averageRGB;
                int rgbValue = (a << 24) | (r << 16) | (g << 8) | b;
                this.ogImage.setRGB(x, y, rgbValue);
            }
        }
    }

    /*
    This method returns a list of colors by dividing the 3d color space evenly
    */
    public Color[] flatDivision(int colorNum){
        int newColorNum=(int)Math.pow((double)Math.ceil(Math.cbrt(colorNum)),3)+1;
        Color[] colors=new Color[newColorNum];/*
        int[] index=this.getMaxIndexFromArray();
        colors[0]=new Color(index[0],index[1],index[2]);
        this.colorList[index[0]][index[1]][index[2]]=0;*/
        int i=0;
        int stepSize=(int)Math.floor(256/Math.cbrt(colorNum));
        for(int r=0;r<255;r+=stepSize){
            for(int g=0;g<255;g+=stepSize){
                for(int b=0;b<255;b+=stepSize){
                    colors[i]=new Color(r,g,b);
                    colors[i].printColor();
                    i++;
                }
            }
        }
        Color[] withoutNulls = Arrays.stream(colors).filter(Objects::nonNull).toArray(Color[]::new);
        return withoutNulls;
    }

    /*
    This method reduces the the colors of the ogImage by going pixel by pixel, and choosing the closest color in the color list to that pixel.
    */
    public void reduceColorSpace(int colorNum){
        Color[] colors=this.flatDivision(colorNum);
;        for(int x=0;x<this.ogImage.getWidth();x++){
            for(int y=0;y<this.ogImage.getHeight();y++){
                int a=(this.ogImage.getRGB(x, y) >> 24) & 0xFF;
                int r=(this.ogImage.getRGB(x, y) >> 16) & 0xFF;
                int g=(this.ogImage.getRGB(x, y) >> 8) & 0xFF;
                int b=this.ogImage.getRGB(x, y) & 0xFF;
                double closestDistance=colors[0].getDistance(r,g,b);
                int index=0;
                for(int z=1;z<colors.length;z++){
                    if(colors[z].getDistance(r,g,b)<closestDistance){
                        closestDistance=colors[z].getDistance(r,g,b);
                        index=z;
                    }
                }

                r=colors[index].getR();
                g=colors[index].getG();
                b=colors[index].getB();
                int rgbValue = (a << 24) | (r << 16) | (g << 8) | b;
                this.ogImage.setRGB(x, y, rgbValue);
            }
        }
    }

    /*
    This method loops through a 3d array and returns the indecies for the maximum value
    */
    public final int[] getMaxIndexFromArray(){
        int max=this.colorList[0][0][0];
        int[] index=new int[3];
        for(int i =0;i<256;i++){
            for(int j=0;j<256;j++){
                for(int k=0;k<256;k++){
                    if(this.colorList[i][j][k]>max){
                        max=this.colorList[i][j][k];
                        index[0]=i;
                        index[1]=j;
                        index[2]=k;
                    }
                }
            }
        }
        return index;
    }
    /*
    This method loops through the image, pixel by pixel, and delegates to pixelThreshold to set the rgb values of each pixel
    */
    public void toBlackAndWhite(double threshold){
        this.toGreyscale();
        for(int y=0;y<this.ogImage.getHeight();y+=1){
            for(int x=0;x<this.ogImage.getWidth();x+=1){ 
                this.pixelThreshold(x, y, threshold);
            }
        }
    }

    public void bayerDither(){
        for(int y=0;y<this.ogImage.getHeight();y+=2){
            for(int x=0;x<this.ogImage.getWidth();x+=2){
                this.pixelThreshold(x, y, 0);
                this.pixelThreshold(x+1, y, 0.5);
                this.pixelThreshold(x, y+1, 0.75);
                this.pixelThreshold(x+1, y+1, 0.25);
            }
        }
    }

    public void floydSteinbergDither(){
        for(int y=0;y<this.ogImage.getHeight();y++){
            for(int x=1;x<this.ogImage.getWidth()-1;x++){
                
            }
        }
    }

    public void pixelThreshold(int x, int y, double threshold){
        int r=(this.ogImage.getRGB(x, y) >> 16) & 0xFF;
        int g=(this.ogImage.getRGB(x, y) >> 8) & 0xFF;
        int b=this.ogImage.getRGB(x, y) & 0xFF;
        if(r>threshold*255){
            r=255;
        }else{
            r=0;
        }

        if(g>threshold*255){
            g=255;
        }else{
            g=0;
        }

        if(b>threshold*255){
            b=255;
        }else{
            b=0;
        }

        this.ogImage.setRGB(x,y,((255 << 24) | (r << 16) | (g << 8) | b));
    }

    public static void main(String[] args){
        Pixelizer pixelizer=new Pixelizer("testImage.jpg");
        pixelizer.reduceColorSpace(Integer.parseInt(args[1]));
        //pixelizer.reduceResolution(Integer.parseInt(args[0]));
        //BufferedImage image =pixelizer.ogImage;
        //pixelizer.toGreyscale();
        //pixelizer.toBlackAndWhite(Double.parseDouble(args[1]));
        //pixelizer.bayerDither();
        
        pixelizer.imageToPNG();
    }
}
