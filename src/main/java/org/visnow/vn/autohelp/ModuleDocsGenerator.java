/*
 *    VisNow
 *    Copyright (C) 2006-2019 University of Warsaw, ICM
 *    Copyright (C) 2020 onward visnow.org
 *    All rights reserved. 
 * 
 *  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 *  This code is free software; you can redistribute it and/or modify it
 *  under the terms of the GNU General Public License version 3, 
 *  or (at your option) any later version, as published by the Free Software Foundation.  
 *  The authors designate this particular file as subject to the "Classpath" exception 
 *  as provided in the LICENSE file that accompanied this code.
 *
 *  This code is distributed in the hope that it will be useful, but WITHOUT
 *  ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 *  FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 *  version 3 for more details (a copy is included in the LICENSE file that
 *  accompanied this code).
 *
 *  You should have received a copy of the GNU General Public License version 3
 *  along with this work; if not, see http://www.gnu.org/licenses/gpl-3.0.txt 
 *
 *  Please contact visnow.org or visit www.visnow.org if you need additional information or
 *  have any questions.
 *
 */
package org.visnow.vn.autohelp;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.StringWriter;
import java.io.Writer;
import java.util.HashMap;
import org.visnow.vn.autohelp.metaparser.MainMetaBlock;
import org.visnow.vn.autohelp.metaparser.MetaBlock;
import org.visnow.vn.engine.core.InputEgg;
import org.visnow.vn.engine.core.ModuleXMLReader;
import org.visnow.vn.engine.core.OutputEgg;
import org.visnow.vn.engine.library.TypesMap;
import org.visnow.vn.engine.library.jar.JarLibReader;
import org.visnow.vn.lib.types.VNDataAcceptor;
import org.visnow.vn.lib.types.VNDataSchema;
import org.visnow.vn.lib.utils.ImageUtils;
import org.visnow.vn.lib.utils.SwingInstancer;

public class ModuleDocsGenerator {

    public static final String MODULE_HELP_TEMPLATE_MD = "org/visnow/vn/autohelp/resources/module_help_template.md";

    public static void main(String[] args) {
        SwingInstancer.swingRunAndWait(new Runnable() {
            @Override
            public void run() {
                String workDir = System.getProperty("user.dir");
                String srcDir = workDir + File.separator + "src" + File.separator + "main" + File.separator + "java";
                String dstDir = workDir + File.separator + "src" + File.separator + "main" + File.separator + "resources" + File.separator + "docs";

                String module = "org.visnow.vn.lib.basic.mappers.VolumeRenderer";

                generateModuleDocs(module, srcDir, dstDir);
                System.exit(0);
            }
        });

    }

    /**
     * Method for generating basic .md documentation for a module
     * 
     * @param module - module class with package (e.g. org.visnow.vn.lib.basic.mappers.VolumeRenderer)
     * @param srcDir - source directory of VisNow code containing library.xml file
     * @param dstDir - destination dir to generate the docs (by default shall be [project_dir]/src/main/resources/docs)
     * @return - sucess flag 
     */
    public static boolean generateModuleDocs(String module, String srcDir, String dstDir) {
        File srcDirF = new File(srcDir);
        if (!srcDirF.exists()) {
            System.err.println("source directory does not exist: " + srcDir);
            return false;
        }

        File dstDirF = new File(dstDir);
        if (!dstDirF.exists()) {
            System.err.println("destination directory does not exist: " + dstDir);
            return false;
        }

        TypesMap typesMap = null;
        try {
            String typesXmlPath = srcDir + File.separator + "types.xml";
            File typesXmlFile = new File(typesXmlPath);
            InputStream is = new FileInputStream(typesXmlFile);
            typesMap = JarLibReader.readTypesMap(is);
            is.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        if (typesMap == null) {
            System.err.println("Error reading types.xml at " + srcDir);
            return false;
        }

        HashMap<String, String> data = new HashMap<String, String>();
        //fill data from module
        try {
            String moduleXmlPath = srcDir + File.separator + module.replace(".", File.separator) + File.separator + "module.xml";

            File moduleXmlFile = new File(moduleXmlPath);
            InputStream is = new FileInputStream(moduleXmlFile);
            if (is == null) {
                System.err.println("Error reading module.xml for module: " + module);
                return false;
            }
            String[] moduleInfo = ModuleXMLReader.getModuleInfoFromStream(module, is, null);
            is.close();
            data.put("module.name", toCapital(moduleInfo[0]));
            data.put("module.description", moduleInfo[2]);

            data.put("module.image", "module_image_" + module + ".png");
            is = new FileInputStream(moduleXmlFile);
            InputEgg[] moduleInputs = ModuleXMLReader.getInputEggsFromStream(module, is, null);
            is.close();

            if (moduleInputs != null && moduleInputs.length > 0) {
                String inputs = "";
                String input;
                Color c;
                for (int i = 0; i < moduleInputs.length; i++) {
                    input = "input" + i;
                    inputs += input;
                    if (i < moduleInputs.length - 1) {
                        inputs += ":";
                    }
                    data.put(input + ".name", moduleInputs[i].getName());
                    data.put(input + ".type", moduleInputs[i].getType().getSimpleName());
                    data.put(input + ".description", moduleInputs[i].getDescription());
                    VNDataAcceptor[] acceptors = moduleInputs[i].getVNDataAcceptors();
                    if (acceptors != null) {
                        String acceptorsString = "";
                        for (int j = 0; j < acceptors.length; j++) {
                            acceptorsString += acceptors[j].toHtmlString() + "<br>";
                        }
                        data.put(input + ".acceptors", acceptorsString);
                    }

                    if (typesMap != null) {
                        c = typesMap.getStyle(moduleInputs[i].getType().getName()).getColor();
                        data.put(input + ".color", color2hex(c));
                    }
                }
                data.put("module.inputs", inputs);
            }

            is = new FileInputStream(moduleXmlFile);
            OutputEgg[] moduleOutputs = ModuleXMLReader.getOutputEggsFromStream(module, is, null);
            is.close();
            if (moduleOutputs != null && moduleOutputs.length > 0) {
                String outputs = "";
                String output;
                Color c;
                for (int i = 0; i < moduleOutputs.length; i++) {
                    output = "output" + i;
                    outputs += output;
                    if (i < moduleOutputs.length - 1) {
                        outputs += ":";
                    }
                    data.put(output + ".name", moduleOutputs[i].getName());
                    data.put(output + ".type", moduleOutputs[i].getType().getSimpleName());
                    data.put(output + ".description", moduleOutputs[i].getDescription());
                    VNDataSchema[] schemas = moduleOutputs[i].getVNDataSchemas();
                    if (schemas != null) {
                        String schemasString = "";
                        for (int j = 0; j < schemas.length; j++) {
                            schemasString += schemas[j].toHtmlString() + "<br>";
                        }
                        data.put(output + ".schemas", schemasString);
                    }

                    if (typesMap != null) {
                        c = typesMap.getStyle(moduleOutputs[i].getType().getName()).getColor();
                        data.put(output + ".color", color2hex(c));
                    }
                }
                data.put("module.outputs", outputs);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }

        if (data.isEmpty()) {
            System.err.println("Error - no data gathered on module: " + module);
            return false;
        }

        try {
            String template = convertStreamToString(new FileInputStream(srcDir + File.separator + MODULE_HELP_TEMPLATE_MD));
            MetaBlock mainBlock = new MainMetaBlock(template, data);
            String out = mainBlock.getParsed();

            String location = dstDir + File.separator + module.replace(".", File.separator) + File.separator + "index.md";
            writeOutput(out, location);

            //generate module image & put to images
            String imagesLocation = dstDir + File.separator + module.replace(".", File.separator) + File.separator + "images";
            File imagesLocationF = new File(imagesLocation);
            if (!imagesLocationF.exists()) {
                imagesLocationF.mkdirs();
            }

            BufferedImage moduleImage = ModuleImageGenerator.createModuleImage(srcDir, module);
            if (moduleImage == null) {
                System.err.println("Error creatinge module image.");
            }
            try {
                String imageFileName = "module_image_" + module + ".png";
                File imgFile = new File(imagesLocation + File.separator + imageFileName);
                ImageUtils.writeImagePNG(moduleImage, imgFile);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
            return true;
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return false;
    }

    public static String toCapital(String str) {
        String[] words = str.split(" ");
        String out = "";
        for (int i = 0; i < words.length; i++) {
            char[] letters = words[i].toCharArray();
            char[] l0 = words[i].substring(0, 1).toUpperCase().toCharArray();
            letters[0] = l0[0];
            out += (new String(letters));
            if (i < words.length - 1) {
                out += " ";
            }
        }
        return out;
    }

    private static String color2hex(Color c) {
        String r = Integer.toHexString(c.getRed() & 0x00ffffff);
        if (r.length() == 0) {
            r = "00";
        } else if (r.length() == 1) {
            r = "0" + r;
        }

        String g = Integer.toHexString(c.getGreen() & 0x00ffffff);
        if (g.length() == 0) {
            g = "00";
        } else if (g.length() == 1) {
            g = "0" + g;
        }

        String b = Integer.toHexString(c.getBlue() & 0x00ffffff);
        if (b.length() == 0) {
            b = "00";
        } else if (b.length() == 1) {
            b = "0" + b;
        }

        return "#" + r + g + b;
    }

    private static String convertStreamToString(InputStream is)
            throws IOException {
        /*
         * To convert the InputStream to String we use the Reader.read(char[]
         * buffer) method. We iterate until the Reader return -1 which means
         * there's no more data to read. We use the StringWriter class to
         * produce the string.
         */
        if (is != null) {
            Writer writer = new StringWriter();

            char[] buffer = new char[1024];
            try {
                Reader reader = new BufferedReader(
                        new InputStreamReader(is, "UTF-8"));
                int n;
                while ((n = reader.read(buffer)) != -1) {
                    writer.write(buffer, 0, n);
                }
            } finally {
                is.close();
            }
            return writer.toString();
        } else {
            return "";
        }
    }

    private static void writeOutput(String str, String filePath) {
        try {
            File f = new File(filePath);
            File parentDir = f.getParentFile();
            if (!parentDir.exists()) {
                parentDir.mkdirs();
            }

            FileOutputStream fos = new FileOutputStream(f);
            Writer out = new OutputStreamWriter(fos, "UTF8");
            out.write(str);
            out.close();
            //System.out.println("stored help file: " + filePath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
