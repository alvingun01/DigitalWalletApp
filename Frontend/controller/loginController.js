angular.module("walletApp").controller("loginController", ['$scope', '$location', 'httpService', function ($scope, $location, httpService) {
    $scope.username = "";
    $scope.password = "";
    $scope.login = function () {
        console.log("Submitting login for:", $scope.username);

        httpService.login($scope.username, $scope.password)
            .then(function (response) {
                console.log("Success", response);
                // On success, redirect to portfolio view
                $location.path("/portfolio");
            })
            .catch(function (error) {
                console.error("Error", error);
                let message = "Invalid credentials";
                if (error.data) {
                    if (typeof error.data === 'string') {
                        message = error.data;
                    } else if (error.data.error) {
                        message = error.data.error;
                    } else if (error.data.message) {
                        message = error.data.message;
                    }
                }
                alert("Login failed: " + message);
            });
    }

}])