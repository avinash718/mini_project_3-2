package com.notifi.service;

import com.mongodb.client.gridfs.GridFSBucket;
import com.mongodb.client.gridfs.GridFSBuckets;
import com.mongodb.client.gridfs.model.GridFSFile;
import com.mongodb.client.gridfs.GridFSDownloadStream;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.mongodb.client.MongoDatabase;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class GridFSService {

    private final GridFSBucket gridFSBucket;

    public GridFSService(MongoDatabase mongoDatabase) {
        this.gridFSBucket = GridFSBuckets.create(mongoDatabase);
    }

    //  UPLOAD FILE
    public String uploadFile(MultipartFile file) throws IOException {

        ObjectId fileId = gridFSBucket.uploadFromStream(
                file.getOriginalFilename(),
                file.getInputStream()
        );

        return fileId.toHexString();
    }

    //  DOWNLOAD FILE
    public byte[] getFile(String id) throws IOException {

    ObjectId objectId = new ObjectId(id);

    GridFSDownloadStream stream =
            gridFSBucket.openDownloadStream(objectId);

    ByteArrayOutputStream outputStream =
            new ByteArrayOutputStream();

    byte[] buffer = new byte[1024];
    int bytesRead;

    while ((bytesRead = stream.read(buffer)) != -1) {
        outputStream.write(buffer, 0, bytesRead);
    }
    return outputStream.toByteArray();
}

    //  DELETE FILE
    public void deleteFile(String id) {
        ObjectId objectId = new ObjectId(id);
        gridFSBucket.delete(objectId);
    }
}