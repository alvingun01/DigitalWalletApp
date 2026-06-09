angular.module("walletApp").controller("signupController", ['$scope', '$location', 'httpService', function ($scope, $location, httpService) {
    $scope.username = "";
    $scope.password = "";
    $scope.signup = function () {
        httpService.signup($scope.username, $scope.password).then(function (response) {
            console.log("Signup success:", response);
            $location.path("/login");
        }).catch(function (error) {
            console.error("Signup error:", error);
            let errMsg = "Signup failed. ";
            if (error.data) {
                if (typeof error.data === 'string') {
                    errMsg += error.data;
                } else {
                    let details = [];
                    for (let key in error.data) {
                        details.push(key + ": " + error.data[key]);
                    }
                    errMsg += details.join(", ");
                }
            }
            alert(errMsg);
        })
    }
}])