package pl.edu.icm.visnow.lib.basic.readers.medreaders.ReadDICOM;

import com.pixelmed.dicom.Attribute;
import com.pixelmed.dicom.AttributeList;
import com.pixelmed.dicom.AttributeTag;
import com.pixelmed.dicom.DicomException;
import com.pixelmed.dicom.TagFromName;
import java.io.File;
import java.io.IOException;

/**
 *
 * @author babor
 */
public class PhilipsTriggerTimeFixer {

    public static void main(String[] args) {
        if(args.length < 2 || args.length > 3) {
            System.out.println("USAGE: PhilipsTriggerTimeFixer <trigger_time_source_file> <trigger_time_destination_file> [trgigger_time_destination_file_new_filepath]");
            System.exit(0);
        }
        
        //String inSrcFilePath = "/workspace2/tetniak_przeplywy/przeplywy/DICOM/S00001/SER00003/I00890";
        //String inDstFilePath = "/workspace2/tetniak_przeplywy/przeplywy/DICOM/S00001/SER00004/I00108";
        //String outDstFilePath = "/workspace2/tetniak_przeplywy/przeplywy/DICOM/S00001/SER00004/I00108_fix";
        
        String inSrcFilePath = args[0];
        String inDstFilePath = args[1];
        String outDstFilePath = (args.length==3?args[2]:args[1]);        

        File inSrcFile = new File(inSrcFilePath);
        File inDstFile = new File(inDstFilePath);
        File outDstFile = new File(outDstFilePath);

        if (!inSrcFile.exists()) {
            System.err.println("ERROR! Input source file does not exist");
            System.exit(1);
        }
        if (!inDstFile.exists()) {
            System.err.println("ERROR! Input destination file does not exist");
            System.exit(1);
        }

        //----------------processing input source file--------------------
        AttributeList atl = new AttributeList();
        try {
            if (!inSrcFile.canRead()) {
                throw new IOException();
            }
            atl.read(inSrcFile, TagFromName.PixelData);
        } catch (IOException ex) {
            System.err.println("ERROR! Cannot read file: " + inSrcFilePath);
            System.exit(1);
        } catch (DicomException ex) {
            System.err.println("ERROR! File is not a DICOM file: " + inSrcFilePath);
            System.exit(1);
        }

        Attribute att = null, att1 = null, att2 = null;
        att = atl.get(TagFromName.TriggerTime);
        try {
            att1 = atl.get(new AttributeTag("0x2001,0x1008"));
            att2 = atl.get(new AttributeTag("0x2001,0x100a"));
        } catch (DicomException ex) {
            System.err.println("ERROR! Cannot create Philips tags");
            System.exit(1);
        }

        if (att == null) {
            System.err.println("ERROR! Source file does not contain 'TriggerTime' DICOM TAG");
            System.exit(1);
        }
        if (att1 == null) {
            System.err.println("ERROR! Source file does not contain Philips '0x2001,0x1008' DICOM TAG");
            System.exit(1);
        }
        if (att2 == null) {
            System.err.println("ERROR! Source file does not contain Philips '0x2001,0x100a' DICOM TAG");
            System.exit(1);
        }

        int tt = att.getSingleIntegerValueOrDefault(-1);
        if(tt<0) {
            System.err.println("ERROR! Source file has faulty 'TriggerTime' DICOM TAG");
            System.exit(1);            
        }
        int srcPhilipsFrameNo = att1.getSingleIntegerValueOrDefault(-1);
        int srcPhilipsSliceNo = att2.getSingleIntegerValueOrDefault(-1);
        
        System.out.println("Source TriggerTime = "+tt);
        System.out.println("Source frame = "+srcPhilipsFrameNo);
        System.out.println("Source slice = "+srcPhilipsSliceNo);
        

        //----------------processing input destination file--------------------
        atl = new AttributeList();
        try {
            if (!inDstFile.canRead()) {
                throw new IOException();
            }
            atl.read(inDstFile);
        } catch (IOException ex) {
            System.err.println("ERROR! Cannot read file: " + inDstFilePath);
            System.exit(1);
        } catch (DicomException ex) {
            System.err.println("ERROR! File is not a DICOM file: " + inDstFilePath);
            System.exit(1);
        }
        
        att = atl.get(TagFromName.TransferSyntaxUID);
        if (att == null) {
            System.err.println("ERROR! Destination file does not contain 'TransferSyntaxUID' DICOM TAG");
            System.exit(1);
        }        
        String tsUID = att.getSingleStringValueOrEmptyString();
        if(tsUID.isEmpty()) {
            System.err.println("ERROR! Destination file does not contain proper 'TransferSyntaxUID' DICOM TAG");
            System.exit(1);
        }        

        att = atl.get(TagFromName.TriggerTime);
        try {
            att1 = atl.get(new AttributeTag("0x2001,0x1008"));
            att2 = atl.get(new AttributeTag("0x2001,0x100a"));
        } catch (DicomException ex) {
            System.err.println("ERROR! Cannot create Philips tags");
            System.exit(1);
        }
        
        if (att == null) {
            System.err.println("ERROR! Destination file does not contain 'TriggerTime' DICOM TAG");
            System.exit(1);
        }        
        if (att1 == null) {
            System.err.println("ERROR! Destination file does not contain Philips '0x2001,0x1008' DICOM TAG");
            System.exit(1);
        }
        if (att2 == null) {
            System.err.println("ERROR! Destination file does not contain Philips '0x2001,0x100a' DICOM TAG");
            System.exit(1);
        }

        int dstPhilipsFrameNo = att1.getSingleIntegerValueOrDefault(-1);
        int dstPhilipsSliceNo = att2.getSingleIntegerValueOrDefault(-1);
        
        System.out.println("Destination frame = "+dstPhilipsFrameNo);
        System.out.println("Destination slice = "+dstPhilipsSliceNo);
        
        //-------------process------------------------
        if(srcPhilipsFrameNo != dstPhilipsFrameNo) {
            System.err.println("ERROR! Source and destination frame number does not match in '0x2001,0x1008' DICOM TAG");
            System.exit(1);            
        }
        if(srcPhilipsSliceNo != dstPhilipsSliceNo) {
            System.err.println("ERROR! Source and destination slice number does not match in '0x2001,0x1008' DICOM TAG");
            System.exit(1);            
        }
        
        System.out.println("OK. Destination and source file match. Processing output.");
        
        try {
            att.setValue(tt);
        } catch(DicomException ex) {
            System.err.println("ERROR! Cannot set destination 'TriggerTime' DICOM TAG");
            System.exit(1);                        
        }
        
        //save
        try {
            atl.write(outDstFile, tsUID, true, true);
        } catch (IOException ex) {
            System.err.println("ERROR! Cannot write destination output file: "+outDstFilePath);
            System.exit(1);                        
        } catch (DicomException ex) {
            System.err.println("ERROR while writting destination output file: "+outDstFilePath);
            System.exit(1);                                    
        }
        System.out.println("Done. Output file written to: "+outDstFilePath);        
    }

}
