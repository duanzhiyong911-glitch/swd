package com.swd.ljdw.general.minio;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import io.minio.*;
import io.minio.errors.*;
import io.minio.messages.Part;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Iterator;
import java.util.List;

@Component
public class MinioClientTemplate extends MinioClient {

    protected MinioClientTemplate(MinioClient client) {
        super(client);
    }

    @Override
    public int calculatePartCount(List<ComposeSource> sources) throws ErrorResponseException, InsufficientDataException, InternalException, InvalidKeyException, InvalidResponseException, IOException, NoSuchAlgorithmException, ServerException, XmlParserException {
        long objectSize = 0L;
        int partCount = 0;
        int i = 0;
        Iterator var6 = sources.iterator();

        do {
            if (!var6.hasNext()) {
                return partCount;
            }

            ComposeSource src = (ComposeSource)var6.next();
            ++i;
            StatObjectResponse stat = this.statObject(new StatObjectArgs(src));
            src.buildHeaders(stat.size(), stat.etag());
            long size = stat.size();
            if (src.length() != null) {
                size = src.length();
            } else if (src.offset() != null) {
                size -= src.offset();
            }

//            if (size < 5242880L && sources.size() != 1 && i != sources.size()) {
//                throw new IllegalArgumentException("source " + src.bucket() + "/" + src.object() + ": size " + size + " must be greater than " + 5242880);
//            }

            objectSize += size;
            if (objectSize > 5497558138880L) {
                throw new IllegalArgumentException("destination object size must be less than 5497558138880");
            }

            if (size > 5368709120L) {
                long count = size / 5368709120L;
                long lastPartSize = size - count * 5368709120L;
                if (lastPartSize > 0L) {
                    ++count;
                } else {
                    lastPartSize = 5368709120L;
                }

                if (lastPartSize < 5242880L && sources.size() != 1 && i != sources.size()) {
                    throw new IllegalArgumentException("source " + src.bucket() + "/" + src.object() + ": for multipart split upload of " + size + ", last part size is less than " + 5242880);
                }

                partCount += (int)count;
            } else {
                ++partCount;
            }
        } while(partCount <= 10000);

        throw new IllegalArgumentException("Compose sources create more than allowed multipart count 10000");
    }

    @Override
    public ObjectWriteResponse composeObject(ComposeObjectArgs args) throws ErrorResponseException, InsufficientDataException, InternalException, InvalidKeyException, InvalidResponseException, IOException, NoSuchAlgorithmException, ServerException, XmlParserException {
        this.checkArgs(args);
        args.validateSse(this.baseUrl);
        List<ComposeSource> sources = args.sources();
        int partCount = this.calculatePartCount(sources);
        if (partCount == 1 && ((ComposeSource)args.sources().get(0)).offset() == null && ((ComposeSource)args.sources().get(0)).length() == null) {
            return this.copyObject(new CopyObjectArgs(args));
        } else {
            Multimap<String, String> headers = this.newMultimap(args.extraHeaders());
            headers.putAll(args.genHeaders());
            CreateMultipartUploadResponse createMultipartUploadResponse = this.createMultipartUpload(args.bucket(), args.region(), args.object(), headers, args.extraQueryParams());
            String uploadId = createMultipartUploadResponse.result().uploadId();
            Multimap<String, String> ssecHeaders = HashMultimap.create();
            if (args.sse() != null && args.sse() instanceof ServerSideEncryptionCustomerKey) {
                ssecHeaders.putAll(this.newMultimap(args.sse().headers()));
            }

            try {
                int partNumber = 0;
                Part[] totalParts = new Part[partCount];
                Iterator var10 = sources.iterator();

                while(true) {
                    while(var10.hasNext()) {
                        ComposeSource src = (ComposeSource)var10.next();
                        long size = src.objectSize();
                        if (src.length() != null) {
                            size = src.length();
                        } else if (src.offset() != null) {
                            size -= src.offset();
                        }

                        long offset = 0L;
                        if (src.offset() != null) {
                            offset = src.offset();
                        }

                        headers = this.newMultimap(src.headers());
                        headers.putAll(ssecHeaders);
                        if (size <= 5368709120L) {
                            ++partNumber;
                            if (src.length() != null) {
                                headers.put("x-amz-copy-source-range", "bytes=" + offset + "-" + (offset + src.length() - 1L));
                            } else if (src.offset() != null) {
                                headers.put("x-amz-copy-source-range", "bytes=" + offset + "-" + (offset + size - 1L));
                            }

                            UploadPartCopyResponse response = this.uploadPartCopy(args.bucket(), args.region(), args.object(), uploadId, partNumber, headers, (Multimap)null);
                            String eTag = response.result().etag();
                            totalParts[partNumber - 1] = new Part(partNumber, eTag);
                        } else {
                            while(size > 0L) {
                                ++partNumber;
                                long startBytes = offset;
                                long endBytes = offset + 5368709120L;
                                if (size < 5368709120L) {
                                    endBytes = offset + size;
                                }

                                Multimap<String, String> headersCopy = this.newMultimap(headers);
                                headersCopy.put("x-amz-copy-source-range", "bytes=" + offset + "-" + endBytes);
                                UploadPartCopyResponse response = this.uploadPartCopy(args.bucket(), args.region(), args.object(), uploadId, partNumber, headersCopy, (Multimap)null);
                                String eTag = response.result().etag();
                                totalParts[partNumber - 1] = new Part(partNumber, eTag);
                                offset = offset;
                                size -= endBytes - startBytes;
                            }
                        }
                    }

                    return this.completeMultipartUpload(args.bucket(), this.getRegion(args.bucket(), args.region()), args.object(), uploadId, totalParts, (Multimap)null, (Multimap)null);
                }
            } catch (RuntimeException var23) {
                this.abortMultipartUpload(args.bucket(), args.region(), args.object(), uploadId, (Multimap)null, (Multimap)null);
                throw var23;
            } catch (Exception var24) {
                this.abortMultipartUpload(args.bucket(), args.region(), args.object(), uploadId, (Multimap)null, (Multimap)null);
                throw var24;
            }
        }
    }
}
