java ^
-Duser.timezone=Europe/Moscow -Duser.language=ru -Duser.country=RU -Dfile.encoding=UTF-8 ^
-Xms256m -Xmx1024m -XX:MetaspaceSize=128m -XX:MaxMetaspaceSize=256m ^
-XX:+UseShenandoahGC -XX:+AlwaysPreTouch -XX:MaxGCPauseMillis=200 -XX:InitiatingHeapOccupancyPercent=50 ^
-Dcom.sun.management.jmxremote ^
-Dcom.sun.management.jmxremote.port=9451 ^
-Dcom.sun.management.jmxremote.authenticate=false ^
-Dcom.sun.management.jmxremote.local.only=true ^
-Dcom.sun.management.jmxremote.ssl=false ^
-jar @project.build.finalName@.jar