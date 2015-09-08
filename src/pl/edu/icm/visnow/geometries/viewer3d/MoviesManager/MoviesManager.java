package pl.edu.icm.visnow.geometries.viewer3d.MoviesManager;

import java.util.ArrayList;
import org.apache.log4j.Logger;

/**
 * @author Norbert Kapiński (norkap@icm.edu.pl) University of Warsaw,
 * Interdisciplinary Centre for Mathematical and Computational Modelling
 * 
 * This class holds and manage information about key frames of a movie.
 * 
 * 
 */


public class MoviesManager {

    protected static Logger LOGGER = Logger.getLogger(MoviesManager.class);
    
    private ArrayList<MovieFrame> keyFrames;
    
    /**
     * init key frame list
     */
    public MoviesManager(){
        keyFrames = new ArrayList<>();
    }
    
    /**
     * adds new frame to the key frames list
     * @param frame new frame
     */
    public void addKeyFrame(MovieFrame frame)
    {
        keyFrames.add(frame);
    }
    /**
     * removes frame from the key frames list
     * @param idx index of the frame to be removed
     */
    public void removeKeyFrame(int idx)
    {
        if(idx>=0 || idx<keyFrames.size()){
            keyFrames.remove(idx);
        }else{
            LOGGER.error(new IndexOutOfBoundsException("idx"+idx+"; size of keyFrames list = "+keyFrames.size()));
        }
    }

    /**
     * Key frames list.
     * @return key frames list 
     */
    
    public ArrayList<MovieFrame> getKeyFrames() {
        return keyFrames;
    }
    
    
}
