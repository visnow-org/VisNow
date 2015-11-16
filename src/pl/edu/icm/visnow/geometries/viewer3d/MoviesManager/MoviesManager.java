package pl.edu.icm.visnow.geometries.viewer3d.MoviesManager;

import java.util.ArrayList;
import org.apache.log4j.Logger;

/**
 *
 * @author norkap
 */


public class MoviesManager {

    protected static Logger LOGGER = Logger.getLogger(MoviesManager.class);
    
    ArrayList<MovieFrame> keyFrames;
    
    public MoviesManager(){
        keyFrames = new ArrayList<>();
    }
    
    public void addKeyFrame(MovieFrame frame)
    {
        keyFrames.add(frame);
    }
    
    public void removeKeyFrame(int idx)
    {
        if(idx>=0 || idx<keyFrames.size()){
            keyFrames.remove(idx);
        }else{
            LOGGER.error(new IndexOutOfBoundsException("idx"+idx+"; size of keyFrames list = "+keyFrames.size()));
        }
    }
}
