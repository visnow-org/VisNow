package pl.edu.icm.visnow.geometries.viewer3d.MoviesManager;

import javax.media.j3d.BranchGroup;
import javax.media.j3d.PointLight;
import javax.media.j3d.Transform3D;
import javax.vecmath.Color3f;
import static net.jafama.FastMath.PI;
import pl.edu.icm.visnow.geometries.geometryTemplates.Reper;
import pl.edu.icm.visnow.geometries.objects.generics.OpenBranchGroup;
import pl.edu.icm.visnow.geometries.objects.generics.OpenTransformGroup;
import pl.edu.icm.visnow.geometries.viewer3d.ObjRotate;

/**
 *
 * @author norkap
 */


public class Camera implements ObjRotate.Listener, TransformCameraGroup.Listener{

    
    private OpenBranchGroup geometryObject;
    private CameraView cameraView;
    private OpenTransformGroup transformObject;
    private PointLight light;
    
    /**
     * init geometry object, camera view and camera light.
     */
    public Camera(){
        Reper reper = new Reper();
        geometryObject = reper.getGeometryObj();
        
        cameraView = new CameraView();
        
        light = new PointLight();
        light.setEnable(false);
        light.setColor(new Color3f(0.8f,0.8f,0.8f));
        light.setCapability(PointLight.ALLOW_STATE_WRITE);
        light.setCapability(PointLight.ALLOW_POSITION_WRITE);
        light.setCapability(PointLight.ALLOW_ATTENUATION_WRITE);
        light.setCapability(PointLight.ALLOW_INFLUENCING_BOUNDS_WRITE);
        
    }
    
    /**
     * returns camera geometry object
     * @return 
     */

    public OpenBranchGroup getGeometryObject() {
        return geometryObject;
    }
    
    /**
     * set initial camera transform object
     * @param transformObjCamera 
     */

    public void setTransformObj(OpenTransformGroup transformObjCamera) {
        this.transformObject = transformObjCamera;
    }

    /**
     * returns camera view branch group
     * @return 
     */
    public BranchGroup getRootBG() {
        return cameraView.getRootBG();
    }
    
    /**
     * initial transform is multiply by the new scene transform so the camera view can remain invariant
     * @param newTransform new transform of the scene
     */

    @Override
    public void sceneTransformChanged(Transform3D newTransform) {
        Transform3D transform = new Transform3D();
        transformObject.getTransform(transform);
        Transform3D cameraViewTransform = new Transform3D();
        cameraViewTransform.mul(newTransform, transform);
        cameraView.sceneTransformChanged(cameraViewTransform);
    }
    
    /**
     * validates and sets the new fov of the camera
     * @param fov 
     */
    
    public void setFoV(int fov){
        if (fov < 20) {
            fov = 20;
        }
        if (fov > 160) {
            fov = 160;
        }
        cameraView.setFieldOfView(PI * fov / 180.);
    }

    /**
     * returns camera point light
     * @return 
     */
    public PointLight getLight() {
        return light;
    }
    
    /**
     * on/off camera light
     * @param lightOnOff 
     */
    
    public void enableLight(boolean lightOnOff){
        light.setEnable(lightOnOff);
    }
    
    /**
     * show camera view
     */
    
    public void show(){
        cameraView.show();
    }
    
    /**
     * adds camera view window close listener
     * @param listener 
     */

    public void addCameraWindowCloseListener(CameraWindowCloseListener listener) {
        cameraView.addWindowCloseListener(listener);
    }

    @Override
    public void transformCameraGroupChanged(Transform3D newTransform) {
        Transform3D transform = new Transform3D();
        cameraView.getViewPlatformTransformGroup().getTransform(transform);
        Transform3D cameraViewTransform = new Transform3D();
        cameraViewTransform.mul(newTransform, transform);
        cameraView.sceneTransformChanged(cameraViewTransform);
    }
}
