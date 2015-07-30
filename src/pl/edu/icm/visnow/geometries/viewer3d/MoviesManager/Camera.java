package pl.edu.icm.visnow.geometries.viewer3d.MoviesManager;

import java.awt.Dimension;
import javax.media.j3d.BoundingSphere;
import javax.media.j3d.BranchGroup;
import javax.media.j3d.Canvas3D;
import javax.media.j3d.PointLight;
import javax.media.j3d.Transform3D;
import javax.swing.JFrame;
import javax.vecmath.Color3f;
import javax.vecmath.Matrix3d;
import javax.vecmath.Point3d;
import javax.vecmath.Point3f;
import javax.vecmath.Vector3d;
import javax.vecmath.Vector3f;
import static net.jafama.FastMath.PI;
import pl.edu.icm.visnow.geometries.geometryTemplates.Reper;
import pl.edu.icm.visnow.geometries.objects.generics.OpenBranchGroup;
import pl.edu.icm.visnow.geometries.objects.generics.OpenTransformGroup;
import pl.edu.icm.visnow.geometries.viewer3d.ObjRotate;

/**
 *
 * @author norkap
 */


public class Camera implements ObjRotate.Listener{

    
    private OpenBranchGroup geometryObject;
    private CameraView cameraView;
    private OpenTransformGroup transformObject;
    private PointLight light;
    
    public Camera(){
        Reper reper = new Reper();
        geometryObject = reper.getGeometryObj();
        
        cameraView = new CameraView();
        Canvas3D canvas = cameraView.getCanvas3D();
        
        light = new PointLight();
        light.setEnable(false);
        light.setColor(new Color3f(0.8f,0.8f,0.8f));
        light.setCapability(PointLight.ALLOW_STATE_WRITE);
        light.setCapability(PointLight.ALLOW_POSITION_WRITE);
        light.setCapability(PointLight.ALLOW_ATTENUATION_WRITE);
        light.setCapability(PointLight.ALLOW_INFLUENCING_BOUNDS_WRITE);
        
        
        JFrame view = new JFrame("camera view");
        view.setPreferredSize(new Dimension(640, 480));
        view.add(canvas);
        view.pack();
        view.setVisible(true);
    }

    public OpenBranchGroup getGeometryObject() {
        return geometryObject;
    }

    public void setTransformObj(OpenTransformGroup transformObjCamera) {
        this.transformObject = transformObjCamera;
    }

    public BranchGroup getRootBG() {
        return cameraView.getRootBG();
    }

    @Override
    public void sceneTransformChanged(Transform3D newTransform) {
        Transform3D transform = new Transform3D();
        transformObject.getTransform(transform);
        Transform3D cameraViewTransform = new Transform3D();
        cameraViewTransform.mul(newTransform, transform);
        cameraView.sceneTransformChanged(cameraViewTransform);
    }
    
    public void setFoV(int fov){
        if (fov < 20) {
            fov = 20;
        }
        if (fov > 160) {
            fov = 160;
        }
        cameraView.setFieldOfView(PI * fov / 180.);
    }

    public PointLight getLight() {
        return light;
    }
    
    public void enableLight(boolean lightOnOff){
        light.setEnable(lightOnOff);
    }
    
    
}
