package com.github.junrar;

import com.github.junrar.rarfile.FileHeader;
import java.io.File;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class Archive {
   public Archive(File file) throws Exception {
   }
   public List<FileHeader> getFileHeaders() { return new ArrayList<FileHeader>(); }
   public void extractFile(FileHeader header, OutputStream out) throws Exception {
   }
   public void close() throws java.io.IOException {
   }
}
