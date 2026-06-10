angular.module("walletApp").controller("portfolioController", ['$scope', '$location', 'httpService', function ($scope, $location, httpService) {
    httpService.getTokensOfUser().then(function (response) {
        console.log(response.data.assets);
        $scope.portfolio = response.data.assets;
    }).catch(function (error) {
        console.log(error);
        $location.path("/login");
    });
    $scope.logout = function () {
        httpService.logout().then(function (response) {
            console.log(response.data);
            $location.path("/login");
        }).catch(function (error) {
            console.log(error);
        });
    }
    $scope.transfer = function () {
        $location.path("/transfer");
    }
    $scope.buy = function () {
        $location.path("/buy");
    }
    $scope.transactions = function () {
        $location.path("/transactions");
    }

}])