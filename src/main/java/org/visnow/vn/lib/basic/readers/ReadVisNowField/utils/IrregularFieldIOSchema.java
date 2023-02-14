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

package org.visnow.vn.lib.basic.readers.ReadVisNowField.utils;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import org.visnow.jscic.IrregularField;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class IrregularFieldIOSchema extends FieldIOSchema
{

    protected IrregularField irregularField;

    public IrregularFieldIOSchema(IrregularField field, File f, String url)
    {
        super(field, f, url);
        irregularField = field;
    }

    protected Map<String, CellSetIOSchema> cellSetSchemas = new HashMap<String, CellSetIOSchema>();

    /**
     * Get the value of fieldSchema
     *
     * @return the value of fieldSchema
     */
    @Override
    public IrregularField getField()
    {
        return irregularField;
    }

}
