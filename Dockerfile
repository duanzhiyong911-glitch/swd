#FROM apache/skywalking-java-agent:9.3.0-java8
# 使用 openjdk:8-jdk 打包的自定义镜像作为基础镜像
FROM 192.168.100.87:8082/saas-openjdk-8:1.0

ARG APP_NAME
ARG WORK_DIR=/home/swd/$APP_NAME
ENV JAR_PATH=$WORK_DIR/$APP_NAME.jar

## 拷贝SkyWalking agent到镜像中
#COPY agent /skywalking/agent

RUN if [ "$APP_NAME" = "cloud-gateway" ]; then \
    cp /skywalking/agent/optional-plugins/apm-spring-cloud-gateway-2.1.x-plugin-9.3.0.jar /skywalking/agent/plugins/apm-spring-cloud-gateway-2.1.x-plugin-9.3.0.jar; \
    fi

# 拷贝应用程序
COPY $APP_NAME/target/$APP_NAME*.jar $WORK_DIR/$APP_NAME.jar

## 参考安装探针的第4步，获得所在地域的探针下载地址，请注意公网地址和VPC地址的区别。
#RUN wget http://arms-apm-cn-hongkong.oss-cn-hongkong.aliyuncs.com/AliyunJavaAgent.zip -O AliyunJavaAgent.zip
## 解压探针。
#RUN unzip AliyunJavaAgent.zip -d /root/

ENTRYPOINT java -javaagent:/skywalking/agent/skywalking-agent.jar \
       -Duser.timezone=Asia/Shanghai \
       -Dspring.profiles.active=${SPRING_PROFILES} \
       ${JAVA_OPTS} \
       -jar ${JAR_PATH}
