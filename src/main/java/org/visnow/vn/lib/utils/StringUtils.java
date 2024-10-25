// <editor-fold defaultstate="collapsed" desc="License"> 
/*
 *    VisNow
 *    Copyright (C) 2006-2019 University of Warsaw, ICM
 *    Copyright (C) 2020 onward visnow.org
 *    All rights reserved. 
 *
 *  This file is part of GNU Classpath.
 *
 *  GNU Classpath is free software; you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation; either version 2, or (at your option)
 *  any later version.
 *
 *  GNU Classpath is distributed in the hope that it will be useful, but
 *  WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 *  General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with GNU Classpath; see the file COPYING.  If not, write to the
 *  University of Warsaw, Interdisciplinary Centre for Mathematical and
 *  Computational Modelling, Pawinskiego 5a, 02-106 Warsaw, Poland.
 *
 *  Linking this library statically or dynamically with other modules is
 *  making a combined work based on this library.  Thus, the terms and
 *  conditions of the GNU General Public License cover the whole
 *  combination.
 *
 *  As a special exception, the copyright holders of this library give you
 *  permission to link this library with independent modules to produce an
 *  executable, regardless of the license terms of these independent
 *  modules, and to copy and distribute the resulting executable under
 *  terms of your choice, provided that you also meet, for each linked
 *  independent module, the terms and conditions of the license of that
 *  module.  An independent module is a module which is not derived from
 *  or based on this library.  If you modify this library, you may extend
 *  this exception to your version of the library, but you are not
 *  obligated to do so.  If you do not wish to do so, delete this
 *  exception statement from your version.
 */
 // </editor-fold> 

package org.visnow.vn.lib.utils;

import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.io.File;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

/**
 *
 ** @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class StringUtils
{

    public static boolean isEqualStringArrays(String[] arr1, String[] arr2)
    {
        if (arr1 == null || arr2 == null)
            return false;

        if (arr1.length != arr2.length)
            return false;

        for (int i = 0; i < arr2.length; i++) {
            if (arr1[i] == null || arr2[i] == null)
                return false;

            if (!arr1[i].equals(arr2[i]))
                return false;
        }

        return true;
    }

    /**
     * Sorts filenames using numerical sort.
     * Example:
     * input: {f1.txt, f10.txt, f2.txt, f9.txt}
     * output: {f1.txt, f2.txt, f9.txt, f10.txt}
     * <p>
     * @param files list of files
     * <p>
     * @return numerically sorted list of filenames
     */
    public static String[] sortFilenameList(File[] files)
    {
        String[] paths = new String[files.length];
        for (int i = 0; i < paths.length; i++) {
            paths[i] = files[i].getAbsolutePath();
        }
        sortFilenameList(paths);
        return paths;
    }

    /**
     * Sorts filenames using numerical sort.
     * Example:
     * input: {f1.txt, f10.txt, f2.txt, f9.txt}
     * output: {f1.txt, f2.txt, f9.txt, f10.txt}
     * <p>
     * @param filenames list of filenames
     */
    public static void sortFilenameList(String[] filenames)
    {
        Comparator<String> comparator = new Comparator<String>()
        {
            @Override
            public int compare(String o1, String o2)
            {
                return getFileId(o1).compareTo(getFileId(o2));
            }

            private Long getFileId(String filePath)
            {
                String[] token = filePath.split("\\.");
                if (token.length == 0) {
                    return -1l;
                }
                String fileName = token[0];
                StringBuilder fileId = new StringBuilder();

                for (int i = fileName.length() - 1; i >= 0; i--) {
                    if (Character.isDigit(fileName.charAt(i))) {
                        fileId.append(fileName.charAt(i));
                    }
                }
                if (fileId.length() == 0) {
                    return -1l;
                }
                long res;
                try {
                    res = Long.parseLong(fileId.reverse().toString());
                } catch (NumberFormatException ex) {
                    res = -1;
                }
                return res;
            }
        };

        Arrays.sort(filenames, comparator);
    }

    public static String join(String[] strings, String separator)
    {
        StringBuffer joined = new StringBuffer();
        for (int i = 0; i < strings.length; i++) {
            if (i != 0) joined.append(separator);
            joined.append(strings[i]);
        }
        return joined.toString();
    }

    /**
     * Invokes toString on every element of input array and returns String array.
     */
    public static String[] toString(Object[] array)
    {
        String[] toStrings = new String[array.length];
        for (int i = 0; i < array.length; i++) toStrings[i] = array[i].toString();
        return toStrings;
    }

    /**
     * @return first element with toString().equals(toStringValue) == true
     *         null if element is not found.
     * <p>
     * @throws NullPointerException if any null array element is found before method exits.
     */
    public static <T> T findByToString(T[] array, String toStringValue)
    {
        for (T element : array) if (element.toString().equals(toStringValue)) return element;

        return null;
    }

    /**
     * Replaces all chars special to .vnf syntax by underscores
     *
     * @param s modified string
     *
     * @return replacement result
     */
    public static String replaceSpecCharsBy_(String s)
    {
        return s.replaceAll("\\s", "_").replaceAll(",", "_").replaceAll("\\.", "_").replaceAll("=", "_").replaceAll(":", "_");
    }

    public static final String[] findBlock(String[] src, int start)
    {
        if (src.length - start < 2)
            return null;
        int depth = 0;
        for (int i = start + 1, j = 0; i < src.length; i++, j++) {
            String s = src[i];
            if (s.contains("{"))
                depth += 1;
            else if (s.contains("}")) {
                depth -= 1;
                if (depth < 0) {
                    if (j == 0)
                        return null;
                    String[] block = new String[j];
                    System.arraycopy(src, start + 1, block, 0, j);
                    return block;
                }
            }
        }
        return null;
    }

    /**
     * finds all quote enclosed substrings in processedLine and replaces each such
     * substring by __n, where n is its number
     * <p>
     * @param processedLine - line to be processed
     * @param substrings    vector of quoted substrings found in the processed string
     * <p>
     * @return processedLine after substitution
     */
    public static String findSubstrings(String processedLine, Vector<String> substrings)
    {
        String[] stringsInLine = processedLine.split("\"");
        substrings.clear();
        if (stringsInLine.length >= 2) {
            for (int i = 1; i < stringsInLine.length; i += 2) {
                substrings.add(stringsInLine[i]);
                processedLine = processedLine.replaceFirst("\"[^\"]*\"", "__" + (i / 2));
            }
        }
        return processedLine;
    }

    /**
     * finds a triple of strings prefix+"red", prefix+"green", prefix+"blue" or prefix+"r", prefix+"g", prefix+"b"
     * or "red"+suffix, "green"+suffix, "blue"+suffix or "r"+suffix, "g"+suffix, "b"+suffix as candidates for RGB
     * coloring components names.
     *
     * @param in an array of strings (component names)
     *
     * @return an array of 3 selected indices or an empty array otherwise
     */
    public static final int[] findRGB(String[] in)
    {
        if (in.length < 3)
            return new int[0];
        String[] trm = new String[in.length];
        String[] low = new String[in.length];
        for (int i = 0; i < in.length; i++) {
            trm[i] = in[i].trim();
            low[i] = trm[i].toLowerCase();
        }

        int ir = -1, ig = -1, ib = -1;    // trying "red"+suffix, "green"+suffix, "blue"+suffix
        for (int i = 0; i < low.length; i++) {
            if (low[i].startsWith("red")) {
                ir = i;
                String suffix = trm[i].substring(3);
                for (int j = 0; j < low.length; j++) {
                    if (low[j].startsWith("green") && suffix.equals(trm[j].substring(5)))
                        ig = j;
                    if (low[j].startsWith("blue") && suffix.equals(trm[j].substring(4)))
                        ib = j;
                }
            }
        }
        if (ir >= 0 && ig >= 0 && ib >= 0)
            return new int[]{ir, ig, ib};
        ir = ig = ib = -1;              // trying "r"+suffix, "g"+suffix, "b"+suffix
        for (int i = 0; i < low.length; i++) {
            if (low[i].startsWith("r")) {
                ir = i;
                String suffix = trm[i].substring(1);
                for (int j = 0; j < low.length; j++) {
                    if (low[j].startsWith("g") && suffix.equals(trm[j].substring(1)))
                        ig = j;
                    if (low[j].startsWith("b") && suffix.equals(trm[j].substring(1)))
                        ib = j;
                }
            }
        }
        if (ir >= 0 && ig >= 0 && ib >= 0)
            return new int[]{ir, ig, ib};

        ir = ig = ib = -1;              // trying prefix+"red,  prefix+"green", prefix+"blue"
        for (int i = 0; i < low.length; i++) {
            if (low[i].endsWith("red")) {
                ir = i;
                String prefix = trm[i].substring(0, trm[i].length() - 3);
                for (int j = 0; j < low.length; j++) {
                    if (low[j].endsWith("green") && prefix.equals(trm[j].substring(0, trm[j].length() - 5)))
                        ig = j;
                    if (low[j].endsWith("blue") && prefix.equals(trm[j].substring(0, trm[j].length() - 4)))
                        ib = j;
                }
            }
        }
        if (ir >= 0 && ig >= 0 && ib >= 0)
            return new int[]{ir, ig, ib};
        ir = ig = ib = -1;              // trying prefix+"r,  prefix+"g", prefix+"b"
        for (int i = 0; i < low.length; i++) {
            if (low[i].endsWith("r")) {
                ir = i;
                String prefix = trm[i].substring(0, trm[i].length() - 1);
                for (int j = 0; j < low.length; j++) {
                    if (low[j].endsWith("g") && prefix.equals(trm[j].substring(0, trm[j].length() - 1)))
                        ig = j;
                    if (low[j].endsWith("b") && prefix.equals(trm[j].substring(0, trm[j].length() - 1)))
                        ib = j;
                }
            }
        }
        if (ir >= 0 && ig >= 0 && ib >= 0)
            return new int[]{ir, ig, ib};

        return new int[0];
    }

    /**
     * Generates the list of column names used in Microsoft Excel.
     *
     * @param ncolumns number of columns
     * @param numericSuffix if true, then numeric suffix (number) is added to each column name.
     * @param numericSuffixInitialValue initial value of numeric suffix. 
     *
     * @return list of column names used in Microsoft Excel.
     */
    public static String[] generateExcelColumnNames(int ncolumns, boolean numericSuffix, int numericSuffixInitialValue)
    {
        if (ncolumns <= 0) {
            return null;
        }
        String[] result = new String[ncolumns];
        for (int i = 0; i < ncolumns; i++) {
            int n = i + 1;
            StringBuilder sb = new StringBuilder();
            while (n > 0) {
                int index = (n - 1) % 26;
                sb.append((char) (index + 'A'));
                n = (n - 1) / 26;
            }
            String name = sb.reverse().toString();
            if(numericSuffix) {
                name += "(" + (numericSuffixInitialValue + i) + ")";
            }
            result[i] = name;

        }
        return result;
    }
    
    /**
     * Converts complex number to a string a+bi.
     * @param c complex number {a, b}
     * @param format string format
     * @return a+bi
     */
    public static String complexToString(float[] c, String format)
    {
        StringBuilder sb = new StringBuilder(String.format(format, c[0]));
        if (c[1] >= 0) {
            sb.append("+");
        }
        sb.append(String.format(format, c[1]));
        sb.append("i");
        return sb.toString();
    }
    
    /**
     * A method for (relatively) smart abbreviation of long names (strings) so that the abbreviated names will not repeat 
     * for a given set of names.
     * When processing a sequence of strings s1, s2, s3 start with an empty set of strings usedAliases
     * and sequentially process inputs by calling findSmartAlias(s1,usedAliases),  findSmartAlias(ss,usedAliases),...
     * @param name         the string to be abbreviated
     * @param usedAliases  a set of already used abbreviations; the method will try to find abbreviation not occuring in this set
     * @return 
     */
    public static final String findSmartAlias(String name, Set<String> usedAliases)
    {
        if (name.startsWith("image_data_"))                //this is a convebtion used by image reader causing spurious aliases
            name = name.substring("image_data_".length()); // stripping leading repeated part
        String[] words = name.split("[ _]+");
        String vowels = "AEIOUYaeiouy";
        String vowelsPattern = "[AEIOUYaeiouy]";
        StringBuilder aliasBuilder = new StringBuilder();
        for (int i = 0; i < Math.min(4, words.length); i++) 
            aliasBuilder.append(words[i].charAt(0));
        String alias = aliasBuilder.toString().toLowerCase();
        if (!usedAliases.contains(alias)) {
            usedAliases.add(alias);
            return alias;
        }
        aliasBuilder = new StringBuilder();
        for (String word : words) {
            String consonantsInWord = word.replaceAll(vowelsPattern, "");
            aliasBuilder.append(consonantsInWord.charAt(0));
            alias = aliasBuilder.toString().toLowerCase();
            if (!usedAliases.contains(alias)) {
                usedAliases.add(alias);
                return alias;
            }
        }
        aliasBuilder = new StringBuilder();
        for (String word : words) {
            if (word == null || word.isEmpty())
                continue;
            int k = -1;
            for (int i = 0; i < 3 && i < word.length() && vowels.contains(word.substring(i, i + 1)); i++) {
                aliasBuilder.append(word.charAt(i));
                k = i;
            }
            for (int i = k + 1; i < 3 && i < word.length() && !vowels.contains(word.substring(i, i + 1)); i++) 
                aliasBuilder.append(word.charAt(i));
            alias = aliasBuilder.toString().toLowerCase();
            if (!usedAliases.contains(alias)) {
                usedAliases.add(alias);
                return alias;
            }
        }
        if (vowelsPattern.contains(words[0].substring(0, 1)))
            aliasBuilder = new StringBuilder(words[0].substring(0, 1));
        else
            aliasBuilder = new StringBuilder();
        
        for (String word : words) {
            String consonantsInWord = word.replaceAll(vowelsPattern, "");
            for (int j = 0; j < consonantsInWord.length(); j++) {
                aliasBuilder.append(consonantsInWord.charAt(j));
                alias = aliasBuilder.toString().toLowerCase();
                if (!usedAliases.contains(alias)) {
                    usedAliases.add(alias);
                    return alias;
                }
            }
        }
        aliasBuilder = new StringBuilder();
        for (String word : words) {
            for (int j = 0; j < word.length(); j++) {
                aliasBuilder.append(word.charAt(j));
                alias = aliasBuilder.toString().toLowerCase();
                if (!usedAliases.contains(alias)) {
                    usedAliases.add(alias);
                    return alias;
                }
            }
        }
        aliasBuilder = new StringBuilder();
        for (String word : words)
            aliasBuilder.append(word.charAt(0));
        for (int i = 0; i < 1000; i++) {
            alias = String.format(aliasBuilder.toString().toLowerCase() + "%d", i);
            if (!usedAliases.contains(alias)) {
                usedAliases.add(alias);
                return alias;
            }
        }
        return name;
    }
    
    public static final Map<String, String> smartAliases(String[] inStrings)
    {
        Map<String, String> aliases = new HashMap<>();
        Set<String> usedAliases = new HashSet<>();
        for (String inString : inStrings) 
            aliases.put(inString, findSmartAlias(inString, usedAliases));
        return aliases;
    }
    
    /**
     * formats the argument to a short string suitable for axis labels etc.
     * uses standard decimal postfixes from the range atto ... Exa for powers of 10
     * @param x a value to be formatted
     * @param step a round number indicating required precision (computable with the Range method)
     * @return x formatted with up to 3 significant digits 
     */
    public static final String format(double x, double step)
    {
        String[] pref1 = {" ", "k", "M", "G", "T", "P", "E"};
        String[] pref0 = {" ", "m", "μ", "n", "p", "f", "a"};
        int n = (int)(Math.round(Math.log10(step))) / 3;
        double p = Math.pow(10, 3 * n);
        int k = Math.abs(n);
        if (k > 6)
            return String.format("%8.2e", x);
        else if (n >= 0)
            return String.format("%6.0f", x / p) + pref1[k];
        else
            return String.format("%6.0f", x / p) + pref0[k];
    }
    
    /**
     * formats the argument to a short string suitable for axis labels etc.
     * uses standard decimal postfixes from the range atto ... Exa for powers of 10
     * @param x a value to be formatted
     * @return x formatted with up to 3 significant digits 
     */
    public static final String format(double x)
    {
        String[] pref1 = {" ", "k", "M", "G", "T", "P", "E"};
        String[] pref0 = {" ", "m", "μ", "n", "p", "f", "a"};
        int n = (int)(Math.round(Math.log10(x))) / 3;
        if (n < 0)
            n -= 1;
        double p = Math.pow(10, 3 * n);
        int k = Math.abs(n);
        if (k > 6)
            return String.format("%8.2e", x);
        String f = x / p < 10 ?  "%6.2f" :
                   x / p < 100 ? "%6.1f" :
                                 "%6.0f";
        String pr = n > 0 ? pref1[k] : pref0[k];
        return String.format(f, x / p) + pr;
    }
    
    protected int maxFormattedNumberLength(Graphics2D gr, float[] thrs, String format)
    {
        FontMetrics fm = gr.getFontMetrics();
        int itemLength = 1;
        for (float t : thrs) {
            int l = fm.stringWidth(String.format(format, t));
            if (l > itemLength)
                itemLength = l;
        }
        return itemLength;
    }
    

    public static String toJavaObjectName(String s)
    {
        char[] chars = s.replaceAll(" +", " ").toCharArray();
        char last = chars[0];
        StringBuilder b = new StringBuilder(new String(new char[]{last}));
        for (int i = 1; i < chars.length; i++) {
            char c = chars[i];
            if (last == ' ')
                b.append(Character.toUpperCase(c));
            else if (c != ' ')
                b.append(c);
            last = c;
        }
        return b.toString();
    }
    
    public static String toJavaClassName(String s)
    {
        char[] chars = s.replaceAll(" +", " ").toCharArray();
        char last = chars[0];
        StringBuilder b = new StringBuilder(new String(new char[]{last}).toUpperCase());
        for (int i = 1; i < chars.length; i++) {
            char c = chars[i];
            if (last == ' ')
                b.append(Character.toUpperCase(c));
            else if (c != ' ')
                b.append(c);
            last = c;
        }
        return b.toString();
    }
    
    public static String toJavaConstant(String s)
    {
        char[] chars = s.replaceAll(" +", "_").toCharArray();
        char last = chars[0];
        StringBuilder b = new StringBuilder();
        b.append(last);
        for (int i = 1; i < chars.length; i++) {
            char c = chars[i];
            if (Character.isLetter(last) && Character.isLowerCase(last) && 
                Character.isLetter(c) &&    Character.isUpperCase(c))
                b.append('_');
            last = c;
            b.append(c);
        }
        return b.toString().toUpperCase();
    }
    
    public static String toSubdirPath(String s)
    {
        return s.replaceAll("\\s","").replaceAll("\\.", File.separator);
    }
    
    public static String toPackagePath(String s)
    {
        return s.replaceAll("\\s","").replaceAll(File.separator, ".");
    }
    
    public static boolean isCorrectPackageName(String str)
    {
        if (str == null || !str.matches("\\S+"))
            return false;
        String[] names = str.split("\\.");
        for (String name : names) {
            if (name == null || name.isEmpty())
                return false;
            if (!name.matches("^[a-zA-Z][a-zA-Z0-9]*$"))
                return false;
        }
        return true;
    }
    
    public static boolean isCorrectPathName(String str)
    {
        if (str == null || !str.matches("\\S+"))
            return false;
        String[] names = str.split(File.separator);
        for (String name : names) {
            if (name == null || name.isEmpty())
                return false;
            if (!name.matches("^[a-zA-Z][a-zA-Z0-9._]*$"))
                return false;
        }
        return true;
    }
    
    public static double round(double val, int nDigits)
    {
        double log = Math.floor(Math.log10(Math.abs(val))) - nDigits;
        double t = Math.round(val / Math.pow(10, log)) * Math.pow(10, log);
        return t * val > 0 ? t : -t;
    }
    
    private StringUtils()
    {
    }

    public static final void main(String[] args)
    {
        String[] in = {
            "lambda", 
            "phi", 
            "lambda_model", 
            "phi_model", 
            "orography", 
            "land_mask", 
            "pressure_msl", 
            "surface_pressure", 
            "temperature", 
            "surface_temperature", 
            "high_cloud_amount", 
            "medium_cloud_amount", 
            "low_cloud_amount", 
            "v_low_cloud_amount", 
            "total_cloud", 
            "total_cloud_top", 
            "cloud_above_0", 
            "cloud_above_0_1", 
            "cloud_above_0_1_octa_base", 
            "cloud_above_1_5_octa_base", 
            "cloud_above_2_5_octa_base", 
            "cloud_above_3_5_octa_base", 
            "cloud_above_4_5_octa_base", 
            "cloud_above_5_5_octa_base", 
            "cloud_above_6_5_octa_base", 
            "cloud_above_7_9_octa_base", 
            "stratocumulus_base", 
            "stratocumulus_top", 
            "dewpoint", 
            "flash_rate", 
            "fog", 
            "large_scale_rain", 
            "large_scale_snow", 
            "relative_humidity", 
            "specific_humidity", 
            "relative_humidity_wrt_water", 
            "storm_location", 
            "surface_wind_shear_land", 
            "visibility_incl_precip", 
            "vis_below_5_km_probability", 
            "wind_shear_msl",  
            "wind_gust",
            "lightning_flashes",
            "graupel_path", 
            "ice_water_path", 
            "sea_ice", 
            "sea_ice_temperature", 
        };
        System.out.println("");
        Map<String, String> aliases = smartAliases(in);
        for (String s : in)
            System.out.printf("%10s <-> %s%n", aliases.get(s), s);
        System.out.println("");
        double[] arg = new double[]{10000000000., 123456789444., 14567, 15, .000000123, .0000123};
        double[] st =  new double[]{1000000000., 1000000000., 1000, 1, .000000001, .000001};
        for (int i = 0; i < st.length; i++) 
            System.out.println(format(arg[i], st[i]) + " " + arg[i]);
        for (int i = 0; i < st.length; i++) 
            System.out.println(format(arg[i]) + " " + arg[i]);
        System.out.println("");
        
        double val = -1234567654e-5;
        System.out.print("" + val + "  ");
        for (int i = 1; i < 10; i++) 
            System.out.printf(" %11.9f", round(val, i));
        System.out.println("");
        for (int i = 0; i < 30; i++) 
            System.out.printf("%6.2f ", round(Math.tan(i * .1), 2));
        System.out.println("");
        System.out.println(toJavaObjectName("convert to id"));
        System.out.println(toJavaClassName("convert to class"));
        System.out.println(toJavaConstant("convert to Constant"));
        System.out.println(toSubdirPath("aqq.bqq cqq"));
        System.out.println(toPackagePath("aqq/bqq/ cqq"));
        System.out.println("");
        String str = "aqq.bqq.cqq";
        System.out.println(str + " " + isCorrectPackageName(str));
        str = "a11.b22.cqq";
        System.out.println(str + " " + isCorrectPackageName(str));
        str = "a11.b 22.cqq";
        System.out.println(str + " " + isCorrectPackageName(str));
        str = "a11.b$22.cqq";
        System.out.println(str + " " + isCorrectPackageName(str));
        str = "11.b22.cqq";
        System.out.println(str + " " + isCorrectPackageName(str));
        System.out.println("");
        str = "aqq/bqq/cqq";
        System.out.println("");
        System.out.println(str + " " + isCorrectPathName(str));
        str = "aqq.bqq/cqq";
        System.out.println(str + " " + isCorrectPathName(str));
        str = "aqq/ bqq/cqq";
        System.out.println(str + " " + isCorrectPathName(str));
        str = "aqq__7/bqq/cqq";
        System.out.println(str + " " + isCorrectPathName(str));
          
        
    }
}
