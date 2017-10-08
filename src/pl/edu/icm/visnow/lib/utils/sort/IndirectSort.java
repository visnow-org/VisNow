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

package pl.edu.icm.visnow.lib.utils.sort;


/**
 * The class provides a single static method returning an array of integers sorted according
 * to the ordering relation defined by a comparator submitted as an argument. 
 * It can be used to generate an array of indices to a collection according to a given ordering
 * 
 *
 * @author Krzysztof S. Nowinski, University of Warsaw, ICM
 */
public class IndirectSort
{
    
    private IndirectComparator comp;
    private int[] indices;
    private int len;
    private int n;
    private int left;
    private int right;
    private int largest;
    
    private IndirectSort()
    {
    }
    
    private IndirectSort(int[] indices, IndirectComparator comp)
    {
        this.indices = indices;
        n = len = indices.length;
        this.comp = comp;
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
        if (left <= n && comp.compare(indices[left], indices[i]) < 0)
            largest = left;
        else
            largest = i;

        if (right <= n && comp.compare(indices[right], indices[largest]) < 0)
            largest = right;
        if (largest != i) {
            exchange(i, largest);
            maxheap(largest);
        }
    }

    private void exchange(int i, int j)
    {
        int u = indices[i];
        indices[i] = indices[j];
        indices[j] = u;
    }

    private void sort()
    {
        buildheap();

        for (int i = n; i > 0; i--) {
            exchange(0, i);
            n -= 1;
            maxheap(0);
        }
    }
    
/**
 * Sorts a given set of n comparable items returning an array of indices to the sorted items.
 * Does not change the sorted items.
 * @param indices indices of sorted items
 * @param comp    an IndirectComparator instance comparing sorted items pointed to by the arguments;
 * @param initialize if true, indices are initialized to the sequence 0,1,2,...
 * must be able to compare items at indices i and j between 0 and n;
 */
    public static final void indirectSort(int[] indices, IndirectComparator comp, boolean initialize)
    {
        if (initialize)
            for (int i = 0; i < indices.length; i++)
                indices[i] = i;
        new IndirectSort(indices, comp).sort();
    }
    
/**
 * Sorts a given set of n comparable items returning an array of indices to the sorted items.
 * Does not change the sorted items.
 * @param n     number of sorted items
 * @param comp  an IndirectComparator instance comparing sorted items pointed to by the arguments;
 * must be able to compare items at indices i and j between 0 and n;
 * @return      an int array containing indices to the sorted items ordered increasingly with respect to the comparator
 */
    public static final int[] indirectSort(int n, IndirectComparator comp)
    {
        int[] ind = new int[n];
        indirectSort(ind, comp, true);
        return ind;
    }
}
