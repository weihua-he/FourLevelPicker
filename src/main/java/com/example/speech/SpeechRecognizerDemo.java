package com.example.speech;

import com.google.api.gax.rpc.ClientStream;
import com.google.api.gax.rpc.ResponseObserver;
import com.google.api.gax.rpc.StreamController;
import com.google.cloud.speech.v1.RecognitionConfig;
import com.google.cloud.speech.v1.RecognitionConfig.AudioEncoding;
import com.google.cloud.speech.v1.SpeechClient;
import com.google.cloud.speech.v1.SpeechRecognitionAlternative;
import com.google.cloud.speech.v1.StreamingRecognitionConfig;
import com.google.cloud.speech.v1.StreamingRecognitionResult;
import com.google.cloud.speech.v1.StreamingRecognizeRequest;
import com.google.cloud.speech.v1.StreamingRecognizeResponse;
import com.google.protobuf.ByteString;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.TargetDataLine;
import java.util.ArrayList;

public class SpeechRecognizerDemo {

  public static void main(String... args) {
    try {
      streamingMicRecognize();
    } catch (Exception e) {
      System.err.println("发生异常: " + e);
      e.printStackTrace();
    }
  }

  public static void streamingMicRecognize() throws Exception {
    System.out.println("正在初始化 Google Cloud Speech Client...");
    System.out.println("注意：请确保已设置 GOOGLE_APPLICATION_CREDENTIALS 环境变量指向您的 JSON 密钥文件。");

    // 响应观察者，用于处理返回的识别结果
    ResponseObserver<StreamingRecognizeResponse> responseObserver =
        new ResponseObserver<StreamingRecognizeResponse>() {
          ArrayList<StreamingRecognizeResponse> responses = new ArrayList<>();

          public void onStart(StreamController controller) {
            System.out.println("连接已建立，开始说话...");
          }

          public void onResponse(StreamingRecognizeResponse response) {
            responses.add(response);
            StreamingRecognitionResult result = response.getResultsList().get(0);
            if (result.getIsFinal()) {
                SpeechRecognitionAlternative alternative = result.getAlternativesList().get(0);
                System.out.printf("最终结果: %s (置信度: %.2f)\n",
                    alternative.getTranscript(), alternative.getConfidence());
            } else {
                // 实时中间结果
                if (result.getAlternativesCount() > 0) {
                    System.out.printf("临时结果: %s\r", result.getAlternativesList().get(0).getTranscript());
                }
            }
          }

          public void onComplete() {
            System.out.println("\n识别流已结束。");
          }

          public void onError(Throwable t) {
            System.err.println("\nAPI 错误: " + t);
          }
        };

    try (SpeechClient client = SpeechClient.create()) {
      ClientStream<StreamingRecognizeRequest> clientStream =
          client.streamingRecognizeCallable().splitCall(responseObserver);

      RecognitionConfig recognitionConfig =
          RecognitionConfig.newBuilder()
              .setEncoding(AudioEncoding.LINEAR16)
              .setLanguageCode("zh-CN") // 默认使用简体中文
              .setSampleRateHertz(16000)
              .build();
      StreamingRecognitionConfig streamingRecognitionConfig =
          StreamingRecognitionConfig.newBuilder().setConfig(recognitionConfig).setInterimResults(true).build();

      StreamingRecognizeRequest request =
          StreamingRecognizeRequest.newBuilder()
              .setStreamingConfig(streamingRecognitionConfig)
              .build();

      clientStream.send(request);

      // 配置麦克风输入
      AudioFormat audioFormat = new AudioFormat(16000, 16, 1, true, false);
      DataLine.Info targetInfo =
          new DataLine.Info(TargetDataLine.class, audioFormat);

      if (!AudioSystem.isLineSupported(targetInfo)) {
        System.out.println("未找到支持的麦克风输入设备。");
        System.out.println("如果在无头服务器上运行，这是正常的。请在有麦克风的本地机器上运行此代码。");
        return;
      }

      TargetDataLine targetDataLine = (TargetDataLine) AudioSystem.getLine(targetInfo);
      targetDataLine.open(audioFormat);
      targetDataLine.start();

      System.out.println("麦克风已开启，请开始说话...");
      System.out.println("按 Ctrl+C 停止");

      long startTime = System.currentTimeMillis();
      // 持续录音 60 秒作为演示，或者直到用户强制停止
      while (System.currentTimeMillis() - startTime < 60000) {
        byte[] data = new byte[6400];
        targetDataLine.read(data, 0, data.length);
        request =
            StreamingRecognizeRequest.newBuilder()
                .setAudioContent(ByteString.copyFrom(data))
                .build();
        clientStream.send(request);
      }
      
      System.out.println("\n演示结束 (60秒超时)");
      clientStream.closeSend();
      targetDataLine.close();
    }
  }
}
