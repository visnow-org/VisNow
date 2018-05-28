//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
/* VisNow
 Copyright (C) 2006-2013 University of Warsaw, ICM

 This file is part of GNU Classpath.

 GNU Classpath is free software; you can redistribute it and/or modify
 it under the terms of the GNU General Public License as published by
 the Free Software Foundation; either version 2, or (at your option)
 any later version.

 GNU Classpath is distributed in the hope that it will be useful, but
 WITHOUT ANY WARRANTY; without even the implied warranty of
 MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 General Public License for more details.

 You should have received a copy of the GNU General Public License
 along with GNU Classpath; see the file COPYING.  If not, write to the
 University of Warsaw, Interdisciplinary Centre for Mathematical and
 Computational Modelling, Pawinskiego 5a, 02-106 Warsaw, Poland.

 Linking this library statically or dynamically with other modules is
 making a combined work based on this library.  Thus, the terms and
 conditions of the GNU General Public License cover the whole
 combination.

 As a special exception, the copyright holders of this library give you
 permission to link this library with independent modules to produce an
 executable, regardless of the license terms of these independent
 modules, and to copy and distribute the resulting executable under
 terms of your choice, provided that you also meet, for each linked
 independent module, the terms and conditions of the license of that
 module.  An independent module is a module which is not derived from
 or based on this library.  If you modify this library, you may extend
 this exception to your version of the library, but you are not
 obligated to do so.  If you do not wish to do so, delete this
 exception statement from your version. */
//</editor-fold>
package pl.edu.icm.visnow.system.main;

import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import javax.media.j3d.Canvas3D;
import javax.media.j3d.GraphicsConfigTemplate3D;
import org.apache.log4j.Logger;

/**
 * @author Bartosz Borucki (babor@icm.edu.pl) University of Warsaw,
 * Interdisciplinary Centre for Mathematical and Computational Modelling
 */
public class VisNowJava3DInit {

    private static GraphicsConfiguration[] initConfigs = null;
    private static int defaultConfig = -1;

    @SuppressWarnings({"unchecked"})
    public static void initJava3D(boolean debug, boolean configureGraphics, Logger logger) {

        //javax.media.j3d.VirtualUniverse vu = new javax.media.j3d.VirtualUniverse();
        Map<String, String> vuMap = javax.media.j3d.VirtualUniverse.getProperties();
        Set<String> vuKeys = vuMap.keySet();
        Iterator<String> vuKeysI = vuKeys.iterator();

        logger.info("-------- Java3D startup info --------");
        logger.info(" * Virtual Universe properties:");

        if (debug) {
            String key;
            while (vuKeysI.hasNext()) {
                key = vuKeysI.next();
                logger.info("    " + key + " = " + vuMap.get(key));
            }
        } else {
            logger.info("    version = " + vuMap.get("j3d.version"));
            logger.info("    vendor = " + vuMap.get("j3d.vendor"));
            logger.info("    specification.version = " + vuMap.get("j3d.specification.version"));
            logger.info("    specification.vendor = " + vuMap.get("j3d.specification.vendor"));
            logger.info("    renderer = " + vuMap.get("j3d.renderer"));
        }

        if (configureGraphics) {
            GraphicsConfigTemplate3D template = new GraphicsConfigTemplate3D();
            GraphicsDevice[] devices = GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices();
            GraphicsDevice defaultDevice = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
            initConfigs = new GraphicsConfiguration[devices.length];

            for (int i = 0; i < devices.length; i++) {
                GraphicsDevice device = devices[i];
                if (device == defaultDevice) {
                    defaultConfig = i;
                }
                template.setSceneAntialiasing(GraphicsConfigTemplate3D.PREFERRED);
                template.setStereo(GraphicsConfigTemplate3D.REQUIRED);
                GraphicsConfiguration gcfg = device.getBestConfiguration(template);
                if (gcfg == null) {
                    template.setStereo(GraphicsConfigTemplate3D.PREFERRED);
                    gcfg = device.getBestConfiguration(template);
                }
                Canvas3D canvas = new Canvas3D(gcfg);
                initConfigs[i] = canvas.getGraphicsConfiguration();
            }
        }

        if (debug) {
            GraphicsConfigTemplate3D template = new GraphicsConfigTemplate3D();
            template.setStereo(javax.media.j3d.GraphicsConfigTemplate3D.PREFERRED);
            template.setSceneAntialiasing(javax.media.j3d.GraphicsConfigTemplate3D.PREFERRED);

            GraphicsConfiguration gcfg = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getBestConfiguration(template);
            javax.media.j3d.Canvas3D c3d = new javax.media.j3d.Canvas3D(gcfg);
            Map c3dMap = c3d.queryProperties();
            Set<String> c3dMapKeys = c3dMap.keySet();
            Iterator<String> c3dMapKeysI = c3dMapKeys.iterator();

            logger.info(" * Canvas3D properties:");
            String key;
            while (c3dMapKeysI.hasNext()) {
                key = c3dMapKeysI.next();
                logger.info("    " + key + " = " + c3dMap.get(key));
            }
            logger.info("");
        }
        logger.info("------------------------------------------");
        logger.info("");
    }

    private VisNowJava3DInit() {
    }

    /**
     * @return returns array of Canvas3D initial GraphicsConfigurations for all
     * screen devices
     */
    public static GraphicsConfiguration[] getInitConfigs() {
        return initConfigs;
    }

    /**
     * @return returns GraphicsConfigurations for selected screen device. If it
     * was not initialized a new one is returned.
     */
    public static GraphicsConfiguration getGraphicsConfiguration(int deviceIndex) {
        if (initConfigs == null) {
            GraphicsDevice[] devices = GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices();
            if (deviceIndex >= devices.length) {
                throw new RuntimeException("ERROR: no such screen device " + deviceIndex);
            }

            GraphicsConfigTemplate3D template = new GraphicsConfigTemplate3D();
            template.setStereo(javax.media.j3d.GraphicsConfigTemplate3D.PREFERRED);
            template.setSceneAntialiasing(javax.media.j3d.GraphicsConfigTemplate3D.PREFERRED);
            return devices[deviceIndex].getBestConfiguration(template);
        }

        if (deviceIndex >= initConfigs.length) {
            throw new RuntimeException("ERROR: no such screen device " + deviceIndex);
        }
        return initConfigs[deviceIndex];
    }

    public static GraphicsConfiguration getGraphicsConfiguration(GraphicsDevice device) {
        if (initConfigs == null) {
            GraphicsConfigTemplate3D template = new GraphicsConfigTemplate3D();
            template.setStereo(javax.media.j3d.GraphicsConfigTemplate3D.PREFERRED);
            template.setSceneAntialiasing(javax.media.j3d.GraphicsConfigTemplate3D.PREFERRED);
            return device.getBestConfiguration(template);
        }

        GraphicsDevice[] devices = GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices();
        for (int i = 0; i < devices.length; i++) {
            if(devices[i] == device) {
                return initConfigs[i];
            }
        }

        throw new RuntimeException("ERROR: no configuration for such screen device");
    }

    public static GraphicsConfiguration getDefaultGraphicsConfiguration() {
        if (initConfigs == null) {
            GraphicsConfigTemplate3D template = new GraphicsConfigTemplate3D();
            template.setStereo(javax.media.j3d.GraphicsConfigTemplate3D.PREFERRED);
            template.setSceneAntialiasing(javax.media.j3d.GraphicsConfigTemplate3D.PREFERRED);
            return GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getBestConfiguration(template);
        }

        return initConfigs[defaultConfig];
    }
    
    /**
     * @return returns index of the GraphicsConfiguration of the default screen
     * device
     */
    public static int getDefaultInitConfigIndex() {
        return defaultConfig;
    }

}
