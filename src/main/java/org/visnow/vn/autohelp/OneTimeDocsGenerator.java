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

import java.io.*;
import java.net.URISyntaxException;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.NamedNodeMap;
import org.xml.sax.SAXException;
import org.visnow.vn.engine.core.ModuleXMLReader;
import org.visnow.vn.engine.library.TypesMap;
import org.visnow.vn.engine.library.jar.JarLibReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import javax.xml.parsers.DocumentBuilderFactory;
import org.visnow.vn.lib.utils.SwingInstancer;

import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.Text;

public class OneTimeDocsGenerator {

    public static final String LIBRARY_XML = "library.xml";
    protected final ArrayList<String> modules;
    protected final ArrayList<String> moduleBases;
    protected final String srcDir;
    protected final String resDir;
    protected TypesMap typesMap;

    public OneTimeDocsGenerator(String srcDir, String resDir, ArrayList<String> modules, ArrayList<String> moduleBases, TypesMap typesMap) {
        this.srcDir = srcDir;
        this.resDir = resDir;
        this.modules = modules;
        this.moduleBases = moduleBases;
        this.typesMap = typesMap;
    }

    public static void main(String[] args) throws IOException {
        SwingInstancer.swingRunAndWait(new Runnable() {
            @Override
            public void run() {
                String workDir = System.getProperty("user.dir");
                String srcDir = workDir + File.separator + "src" + File.separator + "main" + File.separator + "java";
                String resDir = workDir + File.separator + "src" + File.separator + "main" + File.separator + "resources" + File.separator + "docs";
                String libraryXml;
                libraryXml = LIBRARY_XML;
                System.out.println("scanning source dir: " + srcDir + File.separator + libraryXml);
                ArrayList<String> moduleBases = new ArrayList<String>();
                moduleBases.add("org.visnow.vn.lib.basic");
                ArrayList<String> modules = listModules(srcDir + File.separator + libraryXml, moduleBases);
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
                System.out.println("done.");

                System.out.println("storing help files in dir: " + resDir);
                OneTimeDocsGenerator help = new OneTimeDocsGenerator(srcDir, resDir, modules, moduleBases, typesMap);
                try {
                    help.generateDocs();
                    System.out.println("done.");
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                System.exit(0);
            }
        });
    }
    
    public void generateDocs() throws IOException {
        generateDocsFiles();
        printMkdocsNav();
    }

    private void generateDocsFiles() throws IOException {
        System.out.println("Generating help files for modules...");
        for (String module : modules) {
            File f = new File(resDir + File.separator + module.replace(".", File.separator) + File.separator + "index.md");
            if (f.exists()) {
                continue;
            }

            System.out.println(" - generating docs for module: " + module);
            ModuleDocsGenerator.generateModuleDocs(module, this.srcDir, this.resDir);
        }
        System.out.println("...done");
    }

    private void printMkdocsNav() {
        try {
            InputStream is = new FileInputStream(srcDir + File.separator + LIBRARY_XML);
            Node main = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(is).getDocumentElement();
            if (!main.getNodeName().equalsIgnoreCase("library")) {
                throw new Exception("Error in " + LIBRARY_XML);
            }

            processNodeList(main, false, 2);
        } catch (Exception ex) {
            System.err.println("Error reading " + LIBRARY_XML);
            ex.printStackTrace();
        }
    }

    public static String convertStreamToString(InputStream is)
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

    public static ArrayList<String> listModules(String libraryXmlPath, ArrayList<String> packageRootFilters) {
        ArrayList<String> modules = null;
        try {
            File library = new File(libraryXmlPath);
            BufferedReader in = new BufferedReader(new FileReader(library));
            modules = new ArrayList<String>();
            String line;
            String tLine;
            while ((line = in.readLine()) != null) {
                if (!line.contains("<core package=")) {
                    continue;
                }

                tLine = line.trim();
                String module = tLine.substring(15, tLine.lastIndexOf("\""));
                modules.add(module);
            }
        } catch (FileNotFoundException ex) {
            System.err.println("File " + libraryXmlPath + " not found!");
            return null;
        } catch (IOException ex) {
            System.err.println("Error while reading file " + libraryXmlPath);
            return null;
        }

        if (modules == null || modules.isEmpty()) {
            return null;
        }

        //filter
        ArrayList<String> outModules = new ArrayList<String>();
        for (int i = 0; i < modules.size(); i++) {
            boolean found = false;
            String module = modules.get(i);

            for (int j = 0; j < outModules.size(); j++) {
                if (module.equals(outModules.get(j))) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                if (packageRootFilters != null && !packageRootFilters.isEmpty()) {
                    boolean accepted = false;
                    for (int n = 0; n < packageRootFilters.size(); n++) {
                        if (module.startsWith(packageRootFilters.get(n))) {
                            accepted = true;
                            break;
                        }
                    }
                    if (accepted) {
                        outModules.add(module);
                    }
                } else {
                    outModules.add(module);
                }
            }
        }
        return outModules;
    }

    private void processNodeList(Node parentNode, boolean sorted, int level) throws FileNotFoundException, URISyntaxException, IOException, ParserConfigurationException, SAXException {
        String nodeContent = "";

        if (sorted) {
            clipboard = srcDir;
            sortChildNodes(parentNode, false, 1, new ModuleNameComparator());
        }

        NodeList list = parentNode.getChildNodes();
        for (int i = 0; i < list.getLength(); i++) {
            if (list.item(i).getNodeName().equals("folder")) {
                NodeList nlist = list.item(i).getChildNodes();
                if (!checkList(nlist)) {
                    continue;
                }

                boolean sort = false;
                NamedNodeMap atts = list.item(i).getAttributes();
                if (atts != null) {
                    Node n = atts.getNamedItem("autosort");
                    if (n != null) {
                        sort = ("yes").equals(n.getNodeValue());
                    }
                }
                
                for (int j = 0; j < level; j++) {
                    System.out.print("    ");
                }    
                String folderName = ModuleDocsGenerator.toCapital(list.item(i).getAttributes().getNamedItem("name").getNodeValue());
                System.out.println("- '"+folderName+"':");
                
                processNodeList(list.item(i), sort, level+1);
            } else if (list.item(i).getNodeName().equals("core")) {
                if (list.item(i).getAttributes().getNamedItem("package") == null) {
                    continue;
                }

                String modPackage = list.item(i).getAttributes().getNamedItem("package").getNodeValue();
                boolean ok = false;
                for (int j = 0; j < modules.size(); j++) {
                    if (modules.get(j).equals(modPackage)) {
                        ok = true;
                        break;
                    }
                }
                if (!ok) {
                    continue;
                }
                
                for (int j = 0; j < level; j++) {
                    System.out.print("    ");
                }
                String moduleName = null;
                try {
                    String moduleXmlPath = srcDir + File.separator + modPackage.replace(".", File.separator) + File.separator + "module.xml";
                    File moduleXmlFile = new File(moduleXmlPath);
                    InputStream is = new FileInputStream(moduleXmlFile);
                    if (is == null) {
                        System.err.println("Error reading module.xml for module: " + modPackage);
                        return;
                    }
                    String[] moduleInfo = ModuleXMLReader.getModuleInfoFromStream(modPackage, is, null);
                    is.close();
                    moduleName = ModuleDocsGenerator.toCapital(moduleInfo[0]);
                    if(moduleName == null) {
                        System.err.println("Error reading module.xml for module: " + modPackage);
                        return;
                    }
                } catch(Exception ex) {
                    ex.printStackTrace();
                }
                                
                System.out.println("- '"+moduleName+"': '"+modPackage.replace(".", File.separator)+File.separator+"index.md'");

            }
        }
    }

    private boolean checkList(NodeList list) {
        //moduleBases
        //modules
        //list

        if (list == null) {
            return false;
        }

        for (int i = 0; i < list.getLength(); i++) {
            if (list.item(i).getNodeName().equals("core")) {
                if (list.item(i).getAttributes().getNamedItem("package") == null) {
                    continue;
                }

                String modPackage = list.item(i).getAttributes().getNamedItem("package").getNodeValue();

                //check module.xml
                File f = new File(srcDir + File.separator + modPackage.replace('.', File.separatorChar) + File.separator + "module.xml");
                if (!f.exists()) {
                    continue;
                }

                //check in modules list
                boolean ok = false;
                for (int j = 0; j < modules.size(); j++) {
                    if (modules.get(j).equals(modPackage)) {
                        ok = true;
                        break;
                    }
                }
                if (!ok) {
                    continue;
                }

                if (moduleBases != null && !moduleBases.isEmpty()) {
                    //check module bases
                    ok = false;
                    for (int j = 0; j < moduleBases.size(); j++) {
                        if (modPackage.startsWith(moduleBases.get(j))) {
                            ok = true;
                            continue;
                        }
                    }
                    if (!ok) {
                        continue;
                    }
                }
                return true;
            } else if (list.item(i).getNodeName().equals("folder")) {
                NodeList sublist = list.item(i).getChildNodes();
                boolean subcheck = checkList(sublist);
                if (subcheck) {
                    return true;
                }
            }
        }
        return false;
    }

    public static void sortChildNodes(Node node, boolean descending, int depth, Comparator comparator) {

        List nodes = new ArrayList();
        NodeList childNodeList = node.getChildNodes();
        if (depth > 0 && childNodeList.getLength() > 0) {
            for (int i = 0; i < childNodeList.getLength(); i++) {
                Node tNode = childNodeList.item(i);
                sortChildNodes(tNode, descending, depth - 1,
                        comparator);
                // Remove empty text nodes
                if ((!(tNode instanceof Text))
                        || (tNode instanceof Text && ((Text) tNode)
                                .getTextContent().trim().length() > 1)) {
                    nodes.add(tNode);
                }
            }
            Comparator comp = (comparator != null) ? comparator : new DefaultNodeNameComparator();
            if (descending) {
                //if descending is true, get the reverse ordered comparator
                Collections.sort(nodes, Collections.reverseOrder(comp));
            } else {
                Collections.sort(nodes, comp);
            }

            for (Iterator iter = nodes.iterator(); iter.hasNext();) {
                Node element = (Node) iter.next();
                node.appendChild(element);
            }
        }

    }

    static class DefaultNodeNameComparator implements Comparator {

        public int compare(Object arg0, Object arg1) {
            return ((Node) arg0).getNodeName().compareTo(
                    ((Node) arg1).getNodeName());
        }
    }

    private static String clipboard = null;

    static class ModuleNameComparator implements Comparator {

        @Override
        public int compare(Object arg0, Object arg1) {
            if (!(arg0 instanceof Node)) {
                return 0;
            }
            if (!(arg1 instanceof Node)) {
                return 0;
            }

            Node node0 = (Node) arg0;
            Node node1 = (Node) arg1;
            String node0Name = node0.getNodeName();
            String node1Name = node1.getNodeName();

            if (!node0Name.equals("core") || node0.getAttributes().getNamedItem("package") == null) {
                return -1;
            }
            if (!node1Name.equals("core") || node1.getAttributes().getNamedItem("package") == null) {
                return 1;
            }

            //read both module.xml and check names
            String module0Name = "";
            String module1Name = "";

            try {
                String modPackage = node0.getAttributes().getNamedItem("package").getNodeValue();
                File f = new File(clipboard + File.separator + modPackage.replace('.', File.separatorChar) + File.separator + "module.xml");
                InputStream is = new FileInputStream(f);
                String[] moduleInfo = ModuleXMLReader.getModuleInfoFromStream(modPackage, is, null);
                is.close();
                module0Name = ModuleDocsGenerator.toCapital(moduleInfo[0]);
            } catch (Exception ex) {
                return -1;
            }

            try {
                String modPackage = node1.getAttributes().getNamedItem("package").getNodeValue();
                File f = new File(clipboard + File.separator + modPackage.replace('.', File.separatorChar) + File.separator + "module.xml");
                InputStream is = new FileInputStream(f);
                String[] moduleInfo = ModuleXMLReader.getModuleInfoFromStream(modPackage, is, null);
                is.close();
                module1Name = ModuleDocsGenerator.toCapital(moduleInfo[0]);
            } catch (Exception ex) {
                return 1;
            }

            return module0Name.compareTo(module1Name);
        }
    }

}
