 package pl.edu.icm.visnow.lib.basic;

import pl.edu.icm.jscic.FieldType;
import pl.edu.icm.visnow.lib.basic.testdata.DevelopmentTestRegularField.DevelopmentTestRegularField;
import pl.edu.icm.visnow.lib.basic.testdata.TestCells.TestCells;
import pl.edu.icm.visnow.lib.basic.viewers.Viewer3D.Viewer3D;

 public class Argument
    {

        private final Class moduleClass;
        private final String inputPortName;
        private FieldType inputFieldType;
        private final int dimension;
        private final String testFieldModuleName;
        private final String viewerModuleName;
        public static final String TEST_REGULAR_FIELD_MODULE_NAME = DevelopmentTestRegularField.class.getName();
        public static final String TEST_IRREGULAR_FIELD_MODULE_NAME = TestCells.class.getName();
        public static final String VIEWER_MODULE_NAME = Viewer3D.class.getName();

        public Argument(Class moduleClass, String inputPortName, FieldType inputFieldType) {
            this(moduleClass, inputPortName, inputFieldType, 3);
        }
        
        public Argument(Class moduleClass, String inputPortName, FieldType inputFieldType, int dimension)
        {
            this(moduleClass, inputPortName, inputFieldType, dimension, inputFieldType == FieldType.FIELD_REGULAR ? TEST_REGULAR_FIELD_MODULE_NAME : TEST_IRREGULAR_FIELD_MODULE_NAME, VIEWER_MODULE_NAME);
        }
       
        public Argument(Class moduleClass, String inputPortName, FieldType inputFieldType, int dimension, String testFieldModuleName) {
            this(moduleClass, inputPortName, inputFieldType, dimension, testFieldModuleName, VIEWER_MODULE_NAME);
        }
        
        public Argument(Class moduleClass, String inputPortName, FieldType inputFieldType, int dimension, String testFieldModuleName, String viewerModuleName)
        {
            this.moduleClass = moduleClass;
            this.inputPortName = inputPortName;
            this.inputFieldType = inputFieldType;
            this.dimension = dimension;
            this.testFieldModuleName = testFieldModuleName;
            this.viewerModuleName = viewerModuleName;            
        }

        public String getModuleName()
        {
            return moduleClass.getName();
        }

        public String getModuleSimpleName()
        {
            return moduleClass.getSimpleName();
        }

        public String getInputPortName()
        {
            return inputPortName;
        }

        public FieldType getFieldType()
        {
            return inputFieldType;
        }

        public int getDimension()
        {
            return dimension;
        }
        
        public String getTestFieldModuleName()
        {
            return testFieldModuleName;
        }
        
        public String getViewerModuleName()
        {
            return viewerModuleName;
        }
    }