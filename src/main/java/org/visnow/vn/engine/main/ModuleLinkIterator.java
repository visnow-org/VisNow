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

package org.visnow.vn.engine.main;

import org.visnow.vn.engine.core.Output;
import org.visnow.vn.engine.core.Link;
import org.visnow.vn.engine.core.Input;
import java.util.Iterator;
import org.visnow.vn.engine.exception.VNRuntimeException;

/**
 *
 * @author Hubert Orlik-Grzesik, University of Warsaw, ICM
 */
public class ModuleLinkIterator implements Iterator<Link>
{

    private Iterator<Input> inputs;
    private Iterator<Output> outputs;
    private Iterator<Link> links;
    private boolean stillInputs;
    private Link myNext;

    public ModuleLinkIterator(ModuleBox module)
    {
        inputs = module.getInputs().iterator();
        outputs = module.getOutputs().iterator();
        stillInputs = true;
        findNext();
    }

    public ModuleLinkIterator(ModuleBox module, boolean in, boolean out)
    {
        if (in)
            inputs = module.getInputs().iterator();
        if (out)
            outputs = module.getOutputs().iterator();
        stillInputs = in;
        findNext();
    }

    public boolean hasNext()
    {
        return (myNext != null);
    }

    public Link next()
    {
        Link ret = myNext;
        findNext();
        return ret;
    }

    public void remove()
    {
        throw new VNRuntimeException(
            200903000000L,
            "Impossible operation: trying to remove link from moduleLinkIterator.",
            null,
            this,
            Thread.currentThread());
    }

    protected void findNext()
    {
        while (links == null || !links.hasNext())
            if (!findNextPort()) {
                myNext = null;
                return;
            }
        myNext = links.next();
    }

    protected boolean findNextPort()
    {
        if (stillInputs && inputs != null && inputs.hasNext()) {
            links = inputs.next().getLinks().iterator();
            return true;
        }
        stillInputs = false;
        if (outputs != null && outputs.hasNext()) {
            links = outputs.next().getLinks().iterator();
            return true;
        }
        links = null;
        return false;

    }

}
