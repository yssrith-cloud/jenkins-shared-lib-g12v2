import utils.docker.ProjectTypeScanner

def call(Map config = [:]) {

    def imageName = config.imageName
    def imageTag = config.imageTag ?: "1.0.${env.BUILD_NUMBER}"
    def dockerfile = config.dockerfile ?: 'lib.Dockerfile'
    def template = config.template

    if (!imageName) {
        error "ImageName is required!"
    }

    // Automatically detect project type
    def scanner = new ProjectTypeScanner(this)
    def project = scanner.scan()
    env.PROJECT_TYPE = project.type
    env.PROJECT_RUNTIME = project.runtime
    env.PROJECT_BUILD_TOOL = project.tool

    echo "Project Type: ${project.type}"
    echo "Runtime: ${project.runtime}"
    echo "Build Tool: ${project.tool}"

    // Automatically select Dockerfile
    if (!template) {

        if (project.type == 'unknown') {
            error "Unsupported project type!"
        }

        template = "${project.type}.Dockerfile"
    }

    echo "Selected template: ${template}"
    env.DOCKER_TEMPLATE = template

    // Load Dockerfile from Shared Library
    def content = libraryResource("docker/${template}")

    // Generate Dockerfile in workspace
    writeFile(
        file: dockerfile,
        text: content
    )

    if (!fileExists(dockerfile)) {
        error "${dockerfile} is NOT FOUND!"
    }

    def fullImageName = "${imageName}:${imageTag}"

    sh """
        docker build -t ${fullImageName} -f ${dockerfile} .
    """

    echo "Docker image built: ${fullImageName}"

    return fullImageName
}
