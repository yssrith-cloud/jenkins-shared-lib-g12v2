package utils.docker

class ProjectTypeScanner implements Serializable {

    def steps

    ProjectTypeScanner(steps) {
        this.steps = steps
    }

    def scan() {

        // React project
        if (steps.fileExists('package.json')) {
            def content = steps.readFile('package.json')

            if (content.contains('"react"')) {

                if (steps.fileExists('yarn.lock')) {
                    return [
                        type: 'react',
                        runtime: 'node',
                        tool: 'yarn'
                    ]
                }

                return [
                    type: 'react',
                    runtime: 'node',
                    tool: 'npm'
                ]
            }
        }

        // Spring Maven project
        if (steps.fileExists('pom.xml')) {

            if (steps.readFile('pom.xml').contains('spring-boot')) {
                return [
                    type: 'spring',
                    runtime: 'java',
                    tool: 'maven'
                ]
            }
        }

        // Spring Gradle project
        if (steps.fileExists('build.gradle') ||
            steps.fileExists('build.gradle.kts')) {

            def file = steps.fileExists('build.gradle') ?
                'build.gradle' : 'build.gradle.kts'

            if (steps.readFile(file).contains('org.springframework.boot')) {
                return [
                    type: 'spring',
                    runtime: 'java',
                    tool: 'gradle'
                ]
            }
        }

        return [
            type: 'unknown',
            runtime: 'unknown',
            tool: 'unknown'
        ]
    }
}
