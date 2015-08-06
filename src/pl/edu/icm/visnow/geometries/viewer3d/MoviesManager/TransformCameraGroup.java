package pl.edu.icm.visnow.geometries.viewer3d.MoviesManager;

import java.util.ArrayList;
import javax.media.j3d.Transform3D;
import pl.edu.icm.visnow.geometries.objects.generics.OpenTransformGroup;

/**
 *
 * @author norkap
 */


public class TransformCameraGroup extends OpenTransformGroup{
    
    
    ArrayList<Listener> listeners = new ArrayList<>();
    
    public TransformCameraGroup(){
        
    }
    
    public TransformCameraGroup(String name){
        super.setName(name);
    }
    
    public interface Listener{
        public void transformCameraGroupChanged(Transform3D newTransform);
    }
    
    public void setTransform(Transform3D newTransform){
        super.setTransform(newTransform);
        fireTransformChanged(newTransform);
    }
    
    
    private void fireTransformChanged(Transform3D newTransform) {
        for (Listener l : listeners)
            l.transformCameraGroupChanged(newTransform);
    }
    
    public boolean addTransformCameraGroupListener(Listener l){
        return listeners.add(l);
    }
    
    public boolean removeTransformCameraGroupListener(Listener l){
        return listeners.remove(l);
    }
    
}
