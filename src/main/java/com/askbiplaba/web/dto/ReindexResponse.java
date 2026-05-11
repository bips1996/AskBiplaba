package com.askbiplaba.web.dto;

public record ReindexResponse(int filesProcessed, int chunksStored, String message) {
}
