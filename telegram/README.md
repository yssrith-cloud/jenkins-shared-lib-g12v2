'''bash

withCredentials([usernamePassword(credentialsId: 'TELEGRAM_BOT', passwordVariable: 'TOKEN', usernameVariable: 'CHAT_ID')]) {
   sh """
    curl -s -X POST "https://api.telegram.org/bot${TOKEN}/sendMessage" \
        -d "chat_id=${CHAT_ID}" \
        -d "parse_mode=Markdown" \
        -d "text=*Build Status:* Success%0A_Job:_ ${JOB_NAME}"
    """
}
'''