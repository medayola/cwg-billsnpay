#!/bin/bash
#
# app-notification-server    Server sending notifs
#
# chkconfig: 345 70 30
# description: app-notification-server is the server sending notifs
# processname: app-notification-server

RETVAL=0


# Declare variables for app-notification-server
PROG="app-notification-server"
APP_PORT=9991

APP_DIR=/opt/bills-n-pay-apps/app-notification-server


case "$1" in
start)
   echo -n "Starting $PROG: "
   sh $APP_DIR/bin/app-notification-server
   ;;
stop)
   echo -n "Shutting down $PROG: "
   kill -9 $(lsof -i:$APP_PORT | tail -1| awk {'print $2'})
   ;;
restart)
   $0 stop
   $0 start
   ;;
status)
   echo -n "Checking $PROG status: "
   ;;
*)
   echo "Usage: $0 {start|stop|status|restart}"
esac

exit 0







start() {
        echo -n "Starting $PROG: "
        daemon --user $GLASSFISH_USER $ASADMIN start-domain $DOMAIN
        RETVAL=$?
        [ $RETVAL -eq 0 ] && touch $LOCKFILE
        echo
        return $RETVAL
}

stop() {
        echo -n "Shutting down $PROG: "
        $ASADMIN stop-domain domain1 && success || failure
        RETVAL=$?
        [ $RETVAL -eq 0 ] && rm -f $LOCKFILE
        echo
        return $RETVAL
}

status() {
        echo -n "Checking $PROG status: "
        $ASADMIN list-domains | grep $DOMAIN
        RETVAL=$?
        return $RETVAL
}

case "$1" in
    start)
        start
        ;;
    stop)
        stop
        ;;
    status)
        status
        ;;
    restart)
        stop
        start
        ;;
    *)
        echo "Usage: $PROG {start|stop|status|restart}"
        exit 1
        ;;
esac
exit $RETVAL