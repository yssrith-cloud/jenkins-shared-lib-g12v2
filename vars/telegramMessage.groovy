
def call(String status) {

    withCredentials([usernamePassword(
        credentialsId: 'TELEGRAM_BOT',
        usernameVariable: 'CHAT_ID',
        passwordVariable: 'TOKEN'
    )]) {

        withEnv(["BUILD_STATUS=${status}"]) {

            sh '''
                set +x
                curl -fsS -X POST "https://api.telegram.org/bot${TOKEN}/sendMessage" \
                    -d "chat_id=${CHAT_ID}" \
                    --data-urlencode "text=Build Status: ${BUILD_STATUS}
                    Job: ${JOB_NAME}
                    Build Number: ${BUILD_NUMBER}"
            '''
        }
    }
}
