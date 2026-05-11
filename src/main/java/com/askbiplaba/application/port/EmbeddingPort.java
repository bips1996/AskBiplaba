package com.askbiplaba.application.port;

import java.util.List;

public interface EmbeddingPort {

    List<float[]> embedTexts(List<String> texts);
}
