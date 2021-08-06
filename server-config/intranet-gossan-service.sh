#!/bin/bash
#
# @author: jmsanchez@gossan.es
# @description: script start/stop gossan-mq

## script config 
export PROCESS_NAME=intranet-gossan-service
export APP_HOME=/home/gossan/app
export APP_NAME=intranet-gossan.jar
export JAVA_PARAMS="-Dserver.tomcat.basedir=$APP_HOME/tomcat"
export APP_PARAMS=
export APP_LOG=$APP_HOME/log
export PID=

## app config
export GOSSAN_HOME=file:$APP_HOME/
export APP_CONFIG_FILE=$APP_HOME/config/application.properties


# 
main() {
  case "$1" in
          start)
              start_app
          ;;
          stop)
              stop_app
          ;;
          status)
             status_app
          ;;
          restart)
            restart_app
          ;;
          *)
            echo $"Usage: $0 {start|stop|restart|status}"
            exit 1;
          ;;
  esac
}

# recupera pid servicio
app_pid(){
   ps -eaf|grep $APP_NAME |grep java |awk '{print $2}'
}

# escribe en el log
logger() {
        echo $*
}

# 
start_app() {
  PID=$(app_pid)
  if [[ (-n ${PID}) && ($PID -gt 0) ]]; then
        logger "${PROCESS_NAME}(pid ${PID}) is  already running."
        exit;
  fi
  if [ -f $APP_HOME/$APP_NAME ]; then
    logger  "Starting ${PROCESS_NAME}"
    # /bin/su -l ${PROCESS_USER} -c "java $JAVA_PARAMS -jar $APP_HOME/$APP_NAME $APP_CONFIG_FILE $APP_PARAMS  >>$APP_LOG/$PROCESS_NAME.log 2>>$APP_LOG/$PROCESS_NAME.err &"
    /usr/bin/java $JAVA_PARAMS -jar $APP_HOME/$APP_NAME $APP_CONFIG_FILE $APP_PARAMS 
  fi

}

# 
stop_app() {
  PID=$(app_pid)
  if [[ -z ${PID} ]]; then
     logger "${PROCESS_NAME} is not running."
     exit;
  fi
  if [[ (${PID} -gt 0) ]]; then
      logger "Stopping ${PROCESS_NAME}"
      kill -15 $PID
  fi
}

# 
status_app(){
  PID=$(app_pid)
  if [ -n "$PID" ]; then
    logger " $PROCESS_NAME (pid $PID) is running"
  else
    logger " $PROCESS_NAME is stopped"
  fi
}


# 
restart_app(){
  stop_app
  start_app
}


# start script
main $*

exit 0
