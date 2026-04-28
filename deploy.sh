#! /bin/bash

if [ $# != 8 ]; then
  echo "参数缺失，当前参数为: $*"
  exit 2
fi

#外部传给内部的变量脚本
app_name=$1
tag=$2
port=$3
nexus=$4
spring_profiles=$5
java_opts=$6
skywalking_services=$7
docker_memory_limit=$8

echo "获取最新的镜像"
docker pull $nexus/$app_name:$tag

echo "对容器存活进行判断"
if test -n "$(docker ps -a |grep $app_name)" ; then
  echo "停止并且删除容器"
  docker stop $app_name
  docker rm $app_name
else
  echo "未检查到$app_name容器运行"
fi

echo "启动服务"
#有需要添加的环境变量随时添加
#解决无法使用arthas的问题 https://www.cnblogs.com/hellxz/p/16428013.html
docker run -d --network=host --restart=always --memory=$docker_memory_limit --init $port -v /home/saas/logs:/logs -v /home/saas/logs:/root/logs -e SPRING_PROFILES=$spring_profiles -e SW_AGENT_NAMESPACE=$spring_profiles -e SW_AGENT_NAME=$spring_profiles::$app_name -e SW_AGENT_CLUSTER=$spring_profiles -e SW_AGENT_COLLECTOR_BACKEND_SERVICES=$skywalking_services -e JAVA_OPTS="$java_opts" --name $app_name --log-opt max-size=512m --log-opt max-file=4 $nexus/$app_name:$tag