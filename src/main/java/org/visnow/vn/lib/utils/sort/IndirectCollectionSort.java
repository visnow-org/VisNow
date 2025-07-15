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

package org.visnow.vn.lib.utils.sort;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;



/**
 * The class provides static methods sorting an array of integers according
 * to the ordering relation defined by a comparator submitted as an argument.It can be used to generate an array of sorted indices to a 
 collection according to a given ordering
 
 A large version is give sorting a LongLargeArray
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 * @param <T>
 */
public class IndirectCollectionSort<T extends Comparable>
{
    private final Collection<T> collection;
    private final ArrayList<T> references;
    private final int len;
    private int n;
    private int left;
    private int right;
    private int largest;
    
    
    public IndirectCollectionSort(Collection<T> collection)
    {
        this.collection = collection;
        n = len = collection.size();
        references = new ArrayList<T>();
        for (T t : collection) 
            references.add(t);
    }

    private void buildheap()
    {
        n = len - 1;
        for (int i = n / 2; i >= 0; i--)
            maxheap(i);
    }

    private void maxheap(int i)
    {
        left = 2 * i;
        right = 2 * i + 1;
        if (left <= n && (references.get(left).compareTo(references.get(i)) < 0 ||
                          references.get(left).compareTo(references.get(i)) == 0 && left < i))
            largest = left;
        else
            largest = i;

        if (right <= n && (references.get(right).compareTo(references.get(largest)) < 0 || 
                           references.get(right).compareTo(references.get(largest)) == 0 && right < largest))
            largest = right;
        if (largest != i) {
            exchange(i, largest);
            maxheap(largest);
        }
    }

    private void exchange(int i, int j)
    {
        T u = references.get(i);
        references.set(i, references.get(j));
        references.set(j, u);
    }

    public ArrayList<T> sort()
    {
        buildheap();

        for (int i = n; i > 0; i--) {
            exchange(0, i);
            n -= 1;
            maxheap(0);
        }
        return references;
    }
    
    public static final void main(String[] args)
    {
        class Array3 implements Comparable
        {
            public final int[] val;

            public Array3(int v1, int v2, int v3)
            {
                this.val = new int[] {v1, v2, v3};
            }

            @Override
            public int compareTo(Object o)
            {
                if (!(o instanceof Array3))
                    return -1;
                int[] oVal = ((Array3)o).val;
                return oVal[0] > val[0] ? 1 :
                       oVal[0] < val[0] ? -1 :
                       oVal[1] > val[1] ? 1 :
                       oVal[1] < val[1] ? -1 : 
                       oVal[2] > val[2] ? 1 :
                       oVal[2] < val[2] ? -1 : 0;
            }
        }
        
        List<Array3> l = new LinkedList<>();
        l.add(new Array3(1,2,3));
        l.add(new Array3(1,2,1));
        l.add(new Array3(1,1,1));
        l.add(new Array3(2,1,1));
        l.add(new Array3(1,3,1));
        l.add(new Array3(2,1,2));
        l.add(new Array3(2,1,1));
        ArrayList<Array3> sl = new IndirectCollectionSort<>(l).sort();
        for (Array3 arr : sl) {
            System.out.printf("%3d %3d %3d%n", arr.val[0], arr.val[1], arr.val[2]);
        }
    }
}
